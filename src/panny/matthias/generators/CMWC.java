package panny.matthias.generators;

import java.util.Random;

public class CMWC extends Random{ 			//Complimenatry Multiply With Carry
	private static final long serialVersionUID = 1L;

	private static final long b = 4294967295L; //2^32 - 1
	private long carry;
	private long a;		//multiplier
	private int n = 0;

	private int r; 		//number of seed values the generator uses
	private long[] seeds;

	public CMWC(){
		this(new long[] { System.currentTimeMillis() }, System.nanoTime(), 64, 987657110L);
	}

	public CMWC(long[] seeds, long carry, int r, long multiplier){
		setValues(seeds, carry, r, multiplier);
	}

	@Override
	protected int next(int bits){
		long t = a * seeds[n] + carry;
		long div32 = t >>> 32;
		carry = div32 + ((t & b) >= b - div32 ? 1L : 0L);
		seeds[n] = 0xFFFFFFFEL - (t & b) - (carry - div32 << 32) - carry & b;
		long result = seeds[n];
		n = n + 1 & r - 1;
		return (int) (result >>> 32 - bits);
	}

	public void setValues(long[] seeds, long carry, long r, long multiplier){
		setR((int) r);
		this.a = multiplier;
		this.seeds = new long[(int) this.r];

		if(seeds == null || seeds.length == 0) seeds = new long[] { System.currentTimeMillis() };

		this.carry = (carry & b) % multiplier;
		for(int i = 0; i < this.r; ++i){
			if(i < seeds.length) this.seeds[i] = seeds[i] & b;
			else this.seeds[i] = super.nextInt() & b; // generate random seed via java.util.Random.nextInt()

			if(this.seeds[i] == b) this.seeds[i] = 1L;
		}
	}

	// checks if r is a power of 2, if not set r to the default value of 256
	private void setR(int r){
		if((r > 0) && ((r & (r - 1)) == 0)) this.r = r;
		else this.r = 256;
	}
}