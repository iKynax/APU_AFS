# APU_AFS – UML Class Diagram (Model Only)

Generated on 2026-02-04.

## Diagram file
- `docs/class-diagram.puml`
- `docs/class-diagram.drawio`

## Domain relationship diagram (conceptual)
- `docs/domain-class-diagram.puml`
- `docs/domain-class-diagram.drawio`

## How to render
### Option 0: draw.io / diagrams.net
- Open `docs/class-diagram.drawio` in https://app.diagrams.net/ (or VS Code draw.io extension) and export as PNG/PDF.

### Option A: VS Code (recommended)
1. Install the extension **PlantUML** (by jebbs).
2. Open `docs/class-diagram.puml`.
3. Use **PlantUML: Preview Current Diagram** (or export to PNG/SVG).

### Option B: PlantUML CLI (if you have Java)
- Export PNG:
  - `plantuml -tpng docs/class-diagram.puml`
- Export SVG:
  - `plantuml -tsvg docs/class-diagram.puml`

## Notes
- The diagram includes only the 5 classes in `src/com/afs/model/` (`User`, `Student`, `Lecturer`, `Administrator`, `AcademicLeader`).
- GUI (`com.afs.gui`) and core (`com.afs.core`) classes are intentionally excluded.

### Domain relationships you provided
- The domain diagram adds conceptual classes (e.g., `Module`, `Class`, `GradingScale`, `Report`) to show association/aggregation/composition multiplicities.
