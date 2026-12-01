package pavlov24.imagelab.ui;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;
import pavlov24.imagelab.transform.ImageTransform;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Hashtable;
import java.util.concurrent.CancellationException;

/** Общий интерфейс преобразования: строит ползунки по метаданным и показывает пару изображений. */
final class TransformTab extends JPanel {
    private final ImageTransform transform;
    private final ImagePreview sourcePreview=new ImagePreview(), resultPreview=new ImagePreview();
    private final Map<String,Double> values=new LinkedHashMap<>();
    private final JLabel status=new JLabel("Готово");
    private ImageData source;
    private int revision;
    private SwingWorker<TransformComputation,Void> currentWorker;

    TransformTab(ImageTransform transform, ImageData source) {
        super(new BorderLayout(12,12)); this.transform=transform; this.source=source;
        setBorder(BorderFactory.createEmptyBorder(12,14,12,14)); setBackground(new Color(247,249,252));
        for(SliderSpec spec:transform.parameters()) values.put(spec.id(),spec.initialValue());
        add(new JLabel("<html><div style='width:700px'><b>"+transform.description()+"</b></div></html>"),BorderLayout.NORTH);
        JPanel center=new JPanel(new GridLayout(1,2,12,0));center.setOpaque(false);
        center.add(previewColumn("Исходное изображение",sourcePreview));center.add(previewColumn("Результат",resultPreview));add(center,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout(8,8));footer.setOpaque(false);
        JPanel sliders=new JPanel(new GridLayout(0,2,12,4));sliders.setOpaque(false);
        for(SliderSpec spec:transform.parameters()) sliders.add(createSlider(spec));
        footer.add(sliders,BorderLayout.CENTER); footer.add(status,BorderLayout.SOUTH);add(footer,BorderLayout.SOUTH);
        setSource(source);
    }
    void setSource(ImageData source) { this.source=source;sourcePreview.setImage(source.toBufferedImage());recompute(); }
    private JPanel createSlider(SliderSpec spec) {
        JPanel panel=new JPanel(new BorderLayout(4,2));panel.setOpaque(false);
        JLabel label=new JLabel(); JSlider slider=new JSlider(0,ticks(spec),toTick(spec,spec.initialValue()));
        if (spec.id().equals("algorithm") && ticks(spec)==1) {
            slider.setMajorTickSpacing(1); slider.setPaintTicks(true); slider.setPaintLabels(true);
            Hashtable<Integer,JLabel> labels=new Hashtable<>();labels.put(0,new JLabel("Обычный"));labels.put(1,new JLabel("Блочный"));slider.setLabelTable(labels);
        }
        Runnable updateLabel=()->{double value=fromTick(spec,slider.getValue());values.put(spec.id(),value);label.setText(spec.label()+"  "+new DecimalFormat("0.##").format(value));};
        updateLabel.run();slider.addChangeListener(e->{updateLabel.run();recompute();});
        panel.add(label,BorderLayout.NORTH);panel.add(slider,BorderLayout.CENTER);return panel;
    }
    private int ticks(SliderSpec s){return Math.max(1,(int)Math.round((s.max()-s.min())/s.step()));}
    private int toTick(SliderSpec s,double v){return (int)Math.round((v-s.min())/s.step());}
    private double fromTick(SliderSpec s,int tick){return Math.min(s.max(),s.min()+tick*s.step());}
    /** Запускает расчёт в фоне; номер запроса не позволяет старому расчёту заменить новый результат. */
    private void recompute() {
        if(source==null)return;
        int request=++revision;
        if(currentWorker!=null) currentWorker.cancel(true);
        ImageData input=source;
        Map<String,Double> params=Map.copyOf(values);
        status.setText(transform.id().equals("matrix") ? "Вычисляется полное матричное размытие…" : "Вычисление…");
        currentWorker=new SwingWorker<>() {
            protected TransformComputation doInBackground(){
                long started=System.nanoTime();
                ImageData result=transform.apply(input,params);
                return new TransformComputation(result,System.nanoTime()-started);
            }
            protected void done(){
                if(request!=revision || isCancelled())return;
                try {
                    TransformComputation computation=get();
                    resultPreview.setImage(computation.image().toBufferedImage());
                    if(transform.id().equals("matrix")) {
                        status.setText(String.format("Полное разрешение · обработка: %.1f мс",computation.elapsedNanos()/1_000_000.0));
                    } else status.setText("Готово");
                } catch(Exception e) {
                    Throwable cause=e.getCause();
                    if(cause instanceof CancellationException)return;
                    status.setText("Ошибка обработки: "+(cause==null?e.getMessage():cause.getMessage()));
                }
            }
        };
        currentWorker.execute();
    }
    private record TransformComputation(ImageData image,long elapsedNanos) {}
    private JPanel previewColumn(String title,ImagePreview preview){JPanel p=new JPanel(new BorderLayout(4,4));p.setOpaque(false);JLabel label=new JLabel(title);label.setForeground(new Color(51,64,82));p.add(label,BorderLayout.NORTH);preview.setBorder(BorderFactory.createLineBorder(new Color(207,215,226)));p.add(preview,BorderLayout.CENTER);return p;}
}
