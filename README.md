| Задача | Время | Память |
|---|---|---|
| Warehouse | O(rows * cols) | O(cols) |
| Resources | O(n * S) | O(n + S) |
| FirstAid | O(n * (W + 1)) | O(n * (W + 1)) |

S - половина суммы ресурсов, W - вместимость рюкзака.

### Warehouse

Input
```text
3 4
....
.#..
....
```

Output
```text
4
```

### Resources

Input
```text
4
1 5 11 5
```

Output
```text
YES
```

### FirstAid

Input
```text
3 5
2 3
3 4
4 5
```

Output
```text
7
0 1
```
