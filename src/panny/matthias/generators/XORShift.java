package panny.matthias.generators;

import java.util.Random;

public class XORShift extends Random{
	private static final long serialVersionUID = 1L;
	private long seed;

	public XORShift(){
		this(System.currentTimeMillis());
	}

	public XORShift(long seed){
		setValues(seed);
	}

	@Override
	protected int next(int bits){
		long x = seed;
		x ^= (x << 21);		//magic values of 21, 35, 4 result in a periode of 2^64 - 1
		x ^= (x >>> 35);
		x ^= (x << 4);
		seed = x;
		x &= ((1L << bits) - 1);
		return (int) x;
	}

	public void setValues(long seed){
		this.seed = seed;
	}
}
