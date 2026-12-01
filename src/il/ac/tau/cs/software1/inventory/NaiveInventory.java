package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] collected;
	private int num_stored;
	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		this.collected = new Collectible[INITIAL_CAPACITY];
		this.num_stored = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		// TODO: implement
		if (this.num_stored == this.collected.length){
			Collectible[] nc = new Collectible[this.collected.length * 2];
			for (int i=0; i<this.collected.length;i++){
				nc[i] = this.collected[i];
			}
			this.collected = nc;
		}

		this.collected[this.num_stored] = collectible;
		this.num_stored ++;

	}

	@Override
	public float getTotalWeight() {
		float tw = 0;
		for (Collectible c : this.collected){
			if (c != null)
			tw += c.getWeight();
		}
		return tw;
	}

	@Override
	public int getCurrentCount() {
		
		return this.num_stored;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		// TODO: implement
		return this.collected;
	}
}
