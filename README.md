# Maze Solver — DSA Project (Java 17 & Swing)

Ứng dụng trực quan hóa và so sánh các thuật toán tìm đường trong mê cung có trọng số địa hình, xây dựng hoàn toàn bằng **Java 17**, **Java Swing**, **Maven** và **JUnit 5**.

## Tính năng chính
- **Algorithm Visualizer (4 thuật toán)**: Trực quan hóa từng bước mở rộng (`visitedOrder`) và đường đi cuối cùng (`path`) cho **BFS**, **DFS**, **Dijkstra** và **A\*** (heuristic Manhattan).
- **Điều khiển từng bước (Step Controls)**: Hỗ trợ `Play`, `Pause`, `Step Forward`, `Reset` và thanh trượt chỉnh tốc độ thời gian thực.
- **Sinh mê cung & 4 Bản đồ mẫu**:
  - `MazeGenerator`: Recursive Backtracker dạng lặp (dùng `Deque`, không đệ quy), làm tròn kích thước chẵn lên lẻ, phá tường theo `loopRatio` để tạo nhiều đường đi và phân bổ địa hình `MUD`/`WATER` theo `terrainRatio`.
  - `MapPresets`: 4 kịch bản demo cố định (`Standard Maze`, `Dead-End Trap`, `Weighted Swamp`, `Blocked Maze`).
- **Tương tác chỉnh sửa bản đồ**: Click/kéo chuột để bật/tắt tường `WALL`, tô địa hình `MUD` (3), `WATER` (5), `EMPTY` (1) hoặc kéo `START`/`GOAL` trực tiếp trên lưới.
- **So sánh song song (Side-by-Side Comparison)**: Chạy đồng bộ animation 2 thuật toán trên cùng bản đồ và thống kê chênh lệch (`Nodes Explored`, `Path Length`, `Total Cost`, thời gian trung bình đổi sang `ms`).
- **Chế độ chơi thủ công & Sương mù (Manual Play + Fog of War)**: Di chuyển nhân vật bằng phím **WASD / Arrow keys**, hỗ trợ bật/tắt **Fog of War (bán kính 2)** và đối chiếu tổng chi phí người chơi với đường tối ưu của `Dijkstra` khi chạm đích.

## Trọng số địa hình

| Loại ô | Trọng số | Khả năng đi qua |
| :--- | :---: | :---: |
| `EMPTY` | `1` | Có |
| `MUD` | `3` | Có |
| `WATER` | `5` | Có |
| `WALL` | `-1` | Không |

> Chi phí được tính khi bước vào ô (không tính ô `START`), đảm bảo tổng chi phí của đường đi bằng `grid.pathCost(path)`.

## Cấu trúc dự án

```text
src/
├── main/java/com/dsa/maze/
│   ├── Main.java                  # Điểm khởi chạy Swing trên EDT
│   ├── model/                     # Position, CellType, Grid, SolverResult
│   ├── solver/                    # MazeSolver, StubSolver, BFSSolver, DFSSolver, DijkstraSolver, AStarSolver
│   ├── generator/                 # MazeGenerator, MapPresets
│   ├── game/                      # GameEngine, GameState, GameListener, PlayerController
│   ├── analytics/                 # ComparisonService, ComparisonResult
│   └── ui/                        # MainFrame, MazePanel, ControlPanel, MetricsPanel, AnimationController, MockDataFactory
└── test/java/com/dsa/maze/        # Bộ kiểm thử JUnit 5 (model, solver, generator, game, ui, analytics, EdgeCaseTester)
```

## Yêu cầu & Cách chạy

- **Yêu cầu**: JDK 17+, Maven 3.8+
- **Chạy bộ kiểm thử JUnit 5**:
  ```bash
  mvn test
  ```
- **Khởi chạy ứng dụng Swing**:
  ```bash
  mvn exec:java
  ```

## Checklist kiểm thử thủ công giao diện Swing
1. Mở ứng dụng, nạp lần lượt 4 bản đồ mẫu (`Standard Maze`, `Dead-End Trap`, `Weighted Swamp`, `Blocked Maze`) và chạy thử cả 4 thuật toán (`BFS`, `DFS`, `Dijkstra`, `A*`).
2. Trên `Weighted Swamp`, bật **Compare 2 Algorithms** (`BFS` vs `A*`): xác nhận 2 bảng chạy song song đồng bộ, `A*` vòng tránh đầm lầy cho `Total Cost` thấp hơn `BFS`.
3. Trên `Blocked Maze`, xác nhận bảng `Metrics` hiển thị `No Path` và `Total Cost: N/A`.
4. Nhấn `Play`, kéo thanh tốc độ giữa lúc chạy, nhấn `Pause`, nhấn `Step Forward` từng bước, và nhấn `Reset` (giữ nguyên bản đồ, xóa kết quả cũ).
5. Vẽ thêm tường/bùn/nước, thử vẽ `WALL` đè lên `START`/`GOAL` (phải bị chặn), thử kéo `START`/`GOAL` sang ô trống khác; xác nhận không thể sửa lưới trong lúc đang `RUNNING` hoặc `PAUSED`.
6. Sinh mê cung ngẫu nhiên kích thước `51×51` và kiểm tra animation mượt ở tốc độ cao.
7. Bật `Fog of War (radius 2)` và nhấn `Play Manually`, dùng **WASD / Arrow keys** đi tới `GOAL` và xác nhận hộp thoại so sánh chi phí người chơi với `Dijkstra`.
