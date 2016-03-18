package panny.matthias.generators;

import java.util.Random;

public class LinearCongruentialGenerator extends Random{
	private static final long serialVersionUID = 1L;

	private long a; 	//multiplier
	private long c; 	//increment
	private long m; 	//modulus
	private long x; 	//seed
	private int oBits;	//how many bits are used

	public LinearCongruentialGenerator(){
		this(25214903917L, 11, 1L << 48, 48, System.currentTimeMillis());

		//41, 5, 64, 32, egal --> länste Periode = m = 64
	}

	public LinearCongruentialGenerator(long a, long c, long m, int oBits, long seed){
		setValues(a, c, m, oBits, seed);
	}

	public LinearCongruentialGenerator(long seed){
		this();
		setSeedScrambled(seed);
	}

	@Override
	protected int next(int bits){
		x = (a * x + c) % m;
		return (int) (x >>> (oBits - bits));
	}

	//Based on the java.util.Random LCG
	//This method must be used if you want the same resulting values for all data types EXCEPT int
	//@Override
	//   protected int next(int bits) {
	//       long oldseed, nextseed;
	//       long seed = x;
	//       do {
	//           oldseed = seed;
	//           //removes error that would happen with "% m" and also works with numbers that aren't powers of 2 --> is equal to the original version in Java which uses "& m-1"
	//           nextseed = Math.floorMod(a * oldseed + c, m);
	//       } while (!compare(oldseed, nextseed));
	//       return (int)(nextseed >>> (oBits - bits));
	//   }

	//private boolean compare(long oldSeed, long newSeed){
	//	if(x == oldSeed){
	//		x = newSeed;
	//		return true;
	//	}
	//	return false;
	//}

	public void setValues(long a, long c, long m, long oBits, long seed){
		final Long seedWrapper = new Long(seed); //only needed as the compareTo method is not static
		if(Long.signum(a) != 1 || Long.signum(c) == -1 || Long.signum(m) != 1 || Long.signum(seed) == -1 || seedWrapper.compareTo(m) >= 0) throw new IllegalArgumentException("arguments out of range");

		this.a = a;
		this.c = c;
		this.m = m;
		this.oBits = (int) oBits;
		setSeedScrambled(seed);
	}

	/**
	 * Sets the same seed as the java.util.Random setSeed method
	 * 
	 * @param seed
	 */
	private void setSeedScrambled(long seed){
		x = (seed ^ a) % m;
	}
}