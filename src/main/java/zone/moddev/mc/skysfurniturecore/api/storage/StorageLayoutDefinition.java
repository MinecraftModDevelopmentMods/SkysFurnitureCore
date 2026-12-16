package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;

import net.minecraft.util.math.AxisAlignedBB;

/** Content-owned rows, cells and appearance. Core derives the shell, partitions and moving fronts. */
public final class StorageLayoutDefinition {

	private final int columns;
	private final int heightBlocks;
	private final List<StorageCellDefinition> cells;
	private final List<StoragePanel> frame = new ArrayList<>();
	private final List<StoragePanel> frameView = Collections.unmodifiableList(this.frame);
	private final Map<String, List<StoragePanel>> closed = new LinkedHashMap<>();
	private final Map<String, List<StoragePanel>> open = new LinkedHashMap<>();
	private final FurnitureAppearance appearance;
	private final StorageDefinition storage;
	private final PanelledFrameDefinition shell;

	private StorageLayoutDefinition(Builder builder) {
		this.columns = builder.columns;
		this.cells = Collections.unmodifiableList(new ArrayList<>(builder.cells));
		this.appearance = builder.appearance;
		double height = builder.rows.values().stream().mapToDouble(Double::doubleValue).sum();
		this.heightBlocks = (int)Math.ceil(height / 16);
		this.shell = builder.frame.bodyWidthPixels(this.columns * 16).bodyDepthPixels(builder.depth)
			.heightPixels(height).centreXPixels(this.columns * 8).build();

		Map<String, AxisAlignedBB> shellParts = StorageDefinition.builder().frame(this.shell).build().getFrameParts();
		shellParts.forEach((name, box) -> this.frame.add(new StoragePanel(box, name.startsWith("foot_") ? Part.FEET : Part.FRAME, null)));
		double panel = this.shell.getPanelThicknessPixels();
		double divider = this.shell.getDividerThicknessPixels();
		double clearance = this.shell.getDrawerClearancePixels();
		double bottom = shellParts.get("base").maxY * 16;
		double top = shellParts.get("top").minY * 16;
		double back = shellParts.get("back").maxZ * 16;
		double front = this.shell.getFrontPixels();
		Map<String, double[]> rowBounds = new LinkedHashMap<>();
		double y = 0;
		for (Map.Entry<String, Double> row : builder.rows.entrySet()) {
			rowBounds.put(row.getKey(), new double[] {y, y + row.getValue()});
			y += row.getValue();
			if (y < height) this.frame.add(wood(panel, y - divider / 2, back,
				this.columns * 16 - panel, y + divider / 2, front, null));
		}

		StorageDefinition.Builder inventories = StorageDefinition.builder().appearance(this.appearance)
			.interiorWidthPixels(this.columns * 16).interiorCentreXPixels(this.columns * 8)
			.interiorHeightPixels(height).interiorDepthPixels(front + builder.handleDepth - back)
			.interiorFrontPixels(front + builder.handleDepth).drawerTravelPixels(builder.travel);
		Map<String, StorageCellDefinition[]> occupancy = new LinkedHashMap<>();
		builder.rows.keySet().forEach(key -> occupancy.put(key, new StorageCellDefinition[this.columns]));

		for (StorageCellDefinition cell : this.cells) {
			if (!occupancy.containsKey(cell.row) || cell.column + cell.width > this.columns || this.closed.containsKey(cell.key)) {
				throw new IllegalArgumentException("Unknown row, out-of-range columns or duplicate cell: " + cell.key);
			}

			for (int x = cell.column; x < cell.column + cell.width; x++) {
				if (occupancy.get(cell.row)[x] != null) {
					throw new IllegalArgumentException("Overlapping storage cells: " + cell.key);
				}
				occupancy.get(cell.row)[x] = cell;
			}

			double[] row = rowBounds.get(cell.row);
			double left = cell.column * 16 + (cell.column == 0 ? panel : panel / 2) + clearance;
			double right = (cell.column + cell.width) * 16 - (cell.column + cell.width == this.columns ? panel : panel / 2) - clearance;
			double low = (row[0] == 0 ? bottom : row[0] + divider / 2) + clearance;
			double high = (row[1] == height ? top : row[1] - divider / 2) - clearance;
			if (high <= low) {
				throw new IllegalArgumentException("Row is too short for the frame: " + cell.row);
			}

			inventories.drawer(DrawerDefinition.builder(cell.key).titleKey(cell.title).inventoryRows(cell.inventoryRows)
				.frontCentreXPixels((left + right) / 2).frontWidthPixels(right - left)
				.frontBottomPixels(low).frontHeightPixels(high - low)
				.openingTravelPixels(cell.front == StorageCellDefinition.Front.DRAWER ? builder.travel : 0).build());
			this.closed.put(cell.key, this.frontPanels(cell, left, low, back, right, high, front, builder.handleDepth, 0));
			this.open.put(cell.key, this.frontPanels(cell, left, low, back, right, high, front, builder.handleDepth, builder.travel));

			for (int shelf = 1; shelf <= cell.shelves; shelf++) {
				double shelfY = low + (high - low) * shelf / (cell.shelves + 1);
				this.frame.add(wood(left, shelfY, back, right, shelfY + panel / 2, front - panel, null));
			}
		}

		for (Map.Entry<String, StorageCellDefinition[]> row : occupancy.entrySet()) {
			double[] extent = rowBounds.get(row.getKey());
			for (int column = 0; column < this.columns; column++) {
				if (row.getValue()[column] == null) {
					throw new IllegalArgumentException("Unassigned storage cell in row: " + row.getKey());
				}
				if (column > 0 && row.getValue()[column] != row.getValue()[column - 1]) {
					double low = extent[0] == 0 ? bottom : extent[0] + divider / 2;
					double high = extent[1] == height ? top : extent[1] - divider / 2;
					this.frame.add(wood(column * 16 - panel / 2, low, back, column * 16 + panel / 2, high, front, null));
				}
			}
		}

		this.storage = inventories.build();
	}

	private List<StoragePanel> frontPanels(StorageCellDefinition cell, double left, double low, double back,
			double right, double high, double front, double handleDepth, double travel) {
		List<StoragePanel> panels = new ArrayList<>();
		double wall = this.shell.getPanelThicknessPixels() / 2;
		if (cell.front == StorageCellDefinition.Front.DRAWER) {
			panels.add(wood(left, low, back + travel, right, low + wall, front - wall + travel, cell.key));
			panels.add(wood(left, low + wall, back + travel, left + wall, high, front - wall + travel, cell.key));
			panels.add(wood(right - wall, low + wall, back + travel, right, high, front - wall + travel, cell.key));
			panels.add(wood(left + wall, low + wall, back + travel, right - wall, high, back + wall + travel, cell.key));
			panels.add(wood(left, low, front - wall + travel, right, high, front + travel, cell.key));
			handle(panels, cell.key, (left + right) / 2, (low + high) / 2, front + travel, handleDepth, 0, 0);
		} else if (cell.front == StorageCellDefinition.Front.DOUBLE_DOORS) {
			double middle = (left + right) / 2;
			this.door(panels, cell.key, left, low, middle - this.shell.getDrawerClearancePixels() / 2, high,
				front, handleDepth, travel == 0 ? 0 : -1, true);
			this.door(panels, cell.key, middle + this.shell.getDrawerClearancePixels() / 2, low, right, high,
				front, handleDepth, travel == 0 ? 0 : 1, false);
		} else {
			boolean leftHinge = cell.front == StorageCellDefinition.Front.LEFT_DOOR;
			this.door(panels, cell.key, left, low, right, high, front, handleDepth,
				travel == 0 ? 0 : leftHinge ? -1 : 1, leftHinge);
		}

		return Collections.unmodifiableList(panels);
	}

	private void door(List<StoragePanel> panels, String key, double left, double low, double right, double high,
			double front, double handleDepth, int turn, boolean leftHinge) {
		double hinge = leftHinge ? left : right;
		double thickness = this.shell.getPanelThicknessPixels() * 0.75;
		panels.add(new StoragePanel(box(left, low, front - thickness, right, high, front),
			Part.WOOD, key, turn, hinge / 16, front / 16));
		double inset = Math.min(1.5, Math.min(right - left, high - low) / 4);
		panels.add(new StoragePanel(box(left + inset, low + inset, front, right - inset, high - inset, front + 0.0625),
			Part.WOOD, key, turn, hinge / 16, front / 16));
		handle(panels, key, leftHinge ? right - 1.5 : left + 1.5, (low + high) / 2, front, handleDepth, turn, hinge);
	}

	private static void handle(List<StoragePanel> panels, String key, double x, double y, double front,
			double depth, int turn, double hinge) {
		panels.add(new StoragePanel(box(x - 0.375, y - 1, front, x + 0.375, y + 1, front + depth),
			Part.HANDLE, key, turn, hinge / 16, front / 16));
	}

	private static StoragePanel wood(double x, double y, double z, double maxX, double maxY, double maxZ, String cell) {
		return new StoragePanel(box(x, y, z, maxX, maxY, maxZ), Part.WOOD, cell);
	}

	private static AxisAlignedBB box(double x, double y, double z, double maxX, double maxY, double maxZ) {
		return new AxisAlignedBB(x / 16, y / 16, z / 16, maxX / 16, maxY / 16, maxZ / 16);
	}

	/**
	 * Starts a one-column, fourteen-pixel-deep compound unit with no rows or cells.
	 * @return a layout builder; declare rows, assign every column in each row and supply concrete appearance textures
	 */
	public static Builder builder() {
		return new Builder();
	}
	/**
	 * @return occupied horizontal width in whole block columns
	 */
	public int getColumns() {
		return this.columns;
	}
	/**
	 * @return total occupied height, rounded up to whole blocks
	 */
	public int getHeightBlocks() {
		return this.heightBlocks;
	}
	/**
	 * @return the derived storage definition containing every cell's named inventory and opening state
	 */
	public StorageDefinition getStorage() {
		return this.storage;
	}
	/**
	 * @return unmodifiable cell definitions in declaration order
	 */
	public List<StorageCellDefinition> getCells() {
		return this.cells;
	}
	/**
	 * @return unmodifiable structural, partition and internal-shelf panels in layout-local block coordinates
	 */
	public List<StoragePanel> getFramePanels() {
		return this.frameView;
	}
	/**
	 * Selects moving panels for an individual compartment.
	 * @param key stable cell identity
	 * @param opened whether to use its open rather than closed geometry
	 * @return unmodifiable panels, or null if the cell key is unknown
	 */
	public List<StoragePanel> getCellPanels(String key, boolean opened) {
		return (opened ? this.open : this.closed).get(key);
	}
	/**
	 * @return the required concrete texture resources used by the generated dynamic geometry
	 */
	public FurnitureAppearance getAppearance() {
		return this.appearance;
	}

	/**
	 * Declares rows from bottom to top and cells across whole-block columns; Core derives partitions and moving fronts.
	 */
	public static final class Builder {
		private int columns = 1;
		private double depth = 14;
		private double travel = 4;
		private double handleDepth = 0.5;
		private PanelledFrameDefinition.Builder frame = PanelledFrameDefinition.builder();
		private final Map<String, Double> rows = new LinkedHashMap<>();
		private final List<StorageCellDefinition> cells = new ArrayList<>();
		private FurnitureAppearance appearance;

		private Builder() { }
		/**
		 * Sets the unit's width in whole block columns; defaults to one.
		 * @param columns width from 1 to 8, validated by build()
		 * @return this builder
		 */
		public Builder columns(int columns) {
			this.columns = columns;
			return this;
		}
		/**
		 * Sets body depth; defaults to fourteen pixels.
		 * @param depth finite depth greater than one and no greater than sixteen pixels
		 * @return this builder
		 */
		public Builder depthPixels(double depth) {
			this.depth = depth;
			return this;
		}
		/**
		 * Sets opening distance for drawer cells; defaults to four pixels.
		 * @param travel finite distance greater than zero and at most sixteen pixels
		 * @return this builder
		 */
		public Builder drawerTravelPixels(double travel) {
			this.travel = travel;
			return this;
		}
		/**
		 * Sets handle projection beyond closed fronts; defaults to half a pixel.
		 * @param depth finite projection from zero to two pixels
		 * @return this builder
		 */
		public Builder handleDepthPixels(double depth) {
			this.handleDepth = depth;
			return this;
		}
		/**
		 * Supplies the panel-construction style; layout width, depth, height and X centre are derived from the grid.
		 * @param frame non-null panel builder; other thickness, feet and overhang choices are retained
		 * @return this builder
		 */
		public Builder frame(PanelledFrameDefinition.Builder frame) {
			this.frame = Objects.requireNonNull(frame);
			return this;
		}
		/**
		 * Supplies concrete texture resources for every moving panel and frame role.
		 * @param appearance non-null appearance; unresolved model slots cannot be used by the dynamic renderer
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) {
			this.appearance = Objects.requireNonNull(appearance);
			return this;
		}
		/**
		 * Adds one inventory compartment; its row and column span must be distinct from all others.
		 * @param cell non-null cell definition
		 * @return this builder
		 */
		public Builder cell(StorageCellDefinition cell) {
			this.cells.add(Objects.requireNonNull(cell));
			return this;
		}

		/**
		 * Starts a named row, in bottom-to-top order. Set its height to add it to the layout.
		 * @param key non-null row identity, unique within the unit
		 * @return a row-height builder
		 */
		public RowBuilder row(String key) {
			return new RowBuilder(this, key);
		}

		/**
		 * Validates grid limits, row coverage and concrete materials before deriving geometry and inventories.
		 * @return the compound storage layout
		 * @throws IllegalArgumentException if geometry, coverage or identities are invalid or dimensions exceed eight blocks wide/high
		 */
		public StorageLayoutDefinition build() {
			if (this.columns < 1 || this.columns > 8 || this.rows.isEmpty() || this.cells.isEmpty() || this.cells.size() > 64
					|| !Double.isFinite(this.depth) || this.depth <= 1 || this.depth > 16
					|| !Double.isFinite(this.travel) || this.travel <= 0 || this.travel > 16
					|| !Double.isFinite(this.handleDepth) || this.handleDepth < 0 || this.handleDepth > 2) {
				throw new IllegalArgumentException("A storage layout needs bounded columns, rows, cells and positive dimensions");
			}
			if (this.rows.values().stream().mapToDouble(Double::doubleValue).sum() > 128) {
				throw new IllegalArgumentException("A storage layout can be at most eight blocks high");
			}
			if (this.appearance == null) {
				throw new IllegalArgumentException("Supply the layout's appearance");
			}
			for (Part part : Part.values()) {
				this.appearance.getSprite(part);
			}

			return new StorageLayoutDefinition(this);
		}
	}

	/** Finishing a row returns the layout builder, keeping each row's units explicit. */
	public static final class RowBuilder {
		private final Builder parent;
		private final String key;
		private RowBuilder(Builder parent, String key) {
			this.parent = parent;
			this.key = Objects.requireNonNull(key);
		}
		/**
		 * Finishes this row using an explicit block-unit height.
		 * @param blocks positive finite height, allowing fractional blocks
		 * @return the parent layout builder
		 * @throws IllegalArgumentException for an invalid height or duplicate row key
		 */
		public Builder heightBlocks(double blocks) {
			return this.heightPixels(blocks * 16);
		}
		/**
		 * Finishes this row using model pixels.
		 * @param pixels positive finite height; sixteen pixels equal one block
		 * @return the parent layout builder
		 * @throws IllegalArgumentException for an invalid height or duplicate row key
		 */
		public Builder heightPixels(double pixels) {
			if (!Double.isFinite(pixels) || pixels <= 0 || this.parent.rows.containsKey(this.key)) {
				throw new IllegalArgumentException("Rows need unique names and positive heights");
			}
			this.parent.rows.put(this.key, pixels);
			return this.parent;
		}
	}
}
