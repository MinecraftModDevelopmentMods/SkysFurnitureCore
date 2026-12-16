package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.Objects;

/** A named inventory placed in a layout row and column. Geometry comes from the surrounding frame. */
public final class StorageCellDefinition {

	/**
	 * Movement and door style for a compartment's front panels.
	 */
	public enum Front {
		/**
		 * Drawer box slides out by the layout's travel distance.
		 */
		DRAWER,

		/**
		 * Single door with its hinge on the left.
		 */
		LEFT_DOOR,

		/**
		 * Single door with its hinge on the right; default cupboard front.
		 */
		RIGHT_DOOR,

		/**
		 * Two doors opening from opposite outside hinges onto one shared inventory.
		 */
		DOUBLE_DOORS
	}

	final String key;
	final String title;
	final String row;
	final int column;
	final int width;
	final int inventoryRows;
	final int shelves;
	final Front front;

	private StorageCellDefinition(Builder builder) {
		this.key = builder.key;
		this.title = builder.title == null ? builder.key : builder.title;
		this.row = builder.row;
		this.column = builder.column;
		this.width = builder.width;
		this.inventoryRows = builder.inventoryRows;
		this.shelves = builder.shelves;
		this.front = builder.front;
	}

	/**
	 * Starts a one-column, nine-slot drawer compartment.
	 * @param key stable lower-case cell identity used for inventory lookup and saved data
	 * @return the drawer cell builder
	 */
	public static Builder drawer(String key) {
		return new Builder(key, Front.DRAWER);
	}
	/**
	 * Starts a one-column, nine-slot cupboard with a right-hinged door.
	 * @param key stable lower-case cell identity used for inventory lookup and saved data
	 * @return the cupboard cell builder
	 */
	public static Builder cupboard(String key) {
		return new Builder(key, Front.RIGHT_DOOR);
	}
	/**
	 * @return the stable identity of this compartment
	 */
	public String getKey() {
		return this.key;
	}
	/**
	 * @return the door or sliding-drawer style of this compartment
	 */
	public Front getFront() {
		return this.front;
	}
	/**
	 * @return compartment inventory capacity, independent of rendered width or height
	 */
	public int getSlots() {
		return this.inventoryRows * 9;
	}

	/**
	 * Assigns a compartment to a row/column span and chooses its capacity, title and front style.
	 */
	public static final class Builder {
		private final String key;
		private String title;
		private String row;
		private int column;
		private int width = 1;
		private int inventoryRows = 1;
		private int shelves;
		private Front front;

		private Builder(String key, Front front) {
			if (key == null || !key.matches("[a-z0-9_]+")) {
				throw new IllegalArgumentException("A cell needs a stable lower-case key");
			}
			this.key = key;
			this.front = front;
		}

		/**
		 * Sets the compartment's screen title.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder titleKey(String title) {
			this.title = Objects.requireNonNull(title);
			return this;
		}
		/**
		 * Assigns the compartment to one declared row.
		 * @param row non-null row key from the layout builder
		 * @return this builder
		 */
		public Builder row(String row) {
			this.row = Objects.requireNonNull(row);
			return this;
		}
		/**
		 * Sets the starting column of the compartment; defaults to zero.
		 * @param column zero-based non-negative column index
		 * @return this builder
		 */
		public Builder column(int column) {
			this.column = column;
			return this;
		}
		/**
		 * Spans the compartment across adjacent columns without splitting its inventory.
		 * @param width positive column count; defaults to one
		 * @return this builder
		 */
		public Builder columnsWide(int width) {
			this.width = width;
			return this;
		}
		/**
		 * Sets inventory capacity independently of the compartment's physical size.
		 * @param rows number of nine-slot rows from 1 to 24; defaults to one
		 * @return this builder
		 */
		public Builder inventoryRows(int rows) {
			this.inventoryRows = rows;
			return this;
		}

		/** A vanilla chest holds 27 stacks; this describes capacity, independently of the rendered size. */
		public Builder chestCapacity(int chests) {
			this.inventoryRows = Math.multiplyExact(chests, 3);
			return this;
		}
		/**
		 * Uses two outward-opening doors for this one inventory.
		 * @return this builder
		 */
		public Builder doubleDoors() {
			this.front = Front.DOUBLE_DOORS;
			return this;
		}
		/**
		 * Uses a single left-hinged door instead of the default right-hinged cupboard front.
		 * @return this builder
		 */
		public Builder leftHingedDoor() {
			this.front = Front.LEFT_DOOR;
			return this;
		}
		/**
		 * Adds evenly spaced visual shelves inside a cupboard; these do not create additional inventories.
		 * @param count shelf count from zero to sixteen; drawer cells must use zero
		 * @return this builder
		 */
		public Builder internalShelves(int count) {
			this.shelves = count;
			return this;
		}

		/**
		 * Validates row assignment, column span, inventory capacity and internal shelf count.
		 * @return the compartment definition
		 * @throws IllegalArgumentException if its row, capacity or front/shelf combination is invalid
		 */
		public StorageCellDefinition build() {
			if (this.row == null || this.column < 0 || this.width < 1 || this.inventoryRows < 1 || this.inventoryRows > 24
					|| this.shelves < 0 || this.shelves > 16 || this.front == Front.DRAWER && this.shelves != 0) {
				throw new IllegalArgumentException("A cell needs a row, valid columns, 1 to 24 inventory rows and appropriate shelves");
			}

			return new StorageCellDefinition(this);
		}
	}
}
