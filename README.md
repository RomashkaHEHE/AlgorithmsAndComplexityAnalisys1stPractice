### ChannelMixTransform

Input
```text
RGB(128, 96, 64)
r = 50%, g = 100%, b = 0%
```

Output
```text
RGB(64, 96, 0)
```

### MatrixBlurTransform

Input
```text
radius = 1
255 0
0   0
```

Output
```text
64 64
64 64
```

### RotationTransform

Input
```text
angle = 180
1 2
3 4
```

Output
```text
4 3
2 1
```

### SepiaTransform

Input
```text
RGB(255, 255, 255)
amount = 1
```

Output
```text
RGB(255, 255, 204)
```

### AppearWaveEffect

Input
```text
RGB(255, 255, 255)
progress = 0
```

Output
```text
RGB(0, 0, 0)
```

### DisappearWaveEffect

Input
```text
RGB(255, 255, 255)
progress = 1
```

Output
```text
RGB(0, 0, 0)
```

### PulseEffect

Input
```text
RGB(255, 255, 255)
progress = 0.5
```

Output
```text
RGB(128, 128, 128)
```
