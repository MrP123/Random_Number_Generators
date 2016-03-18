package panny.matthias.generators;

import java.util.Random;

public class MersenneTwister extends Random{
	private static final long serialVersionUID = 1L;

	private final static int N = 624;
	private final static int M = 397;
	private final static int MAGIC[] = { 0x0, 0x9908b0df };
	private final static int MAGIC_FACTOR1 = 1812433253;
	private final static int MAGIC_FACTOR2 = 1664525;
	private final static int MAGIC_FACTOR3 = 1566083941;
	private final static int MAGIC_MASK1 = 0x9d2c5680;
	private final static int MAGIC_MASK2 = 0xefc60000;
	private final static int MAGIC_SEED = 19650218;
	private final static int UPPER_MASK = 0x80000000;
	private final static int LOWER_MASK = 0x7fffffff;

	private final static int[] DEFAULT_TEST_SEED = { 0x123, 0x234, 0x345, 0x456 };

	private int[] mt = new int[N];
	private int mtIndex;

	//MT19937 
	public MersenneTwister(){
		this(DEFAULT_TEST_SEED);
	}

	public MersenneTwister(int[] seed){
		setSeed(seed);
	}

	private void setSeed(int seed){
		mt[0] = seed;
		for(mtIndex = 1; mtIndex < N; mtIndex++){
			mt[mtIndex] = (MAGIC_FACTOR1 * (mt[mtIndex - 1] ^ (mt[mtIndex - 1] >>> 30)) + mtIndex);
		}
	}

	private void setSeed(int[] seed){
		int i = 1, j = 0;
		int k = Math.max(N, seed.length);
		setSeed(MAGIC_SEED);
		for(; k > 0; k--){
			mt[i] = (mt[i] ^ ((mt[i - 1] ^ (mt[i - 1] >>> 30)) * MAGIC_FACTOR2)) + seed[j] + j;
			i++;
			j++;
			if(i >= N){
				mt[0] = mt[N - 1];
				i = 1;
			}
			if(j >= seed.length) j = 0;
		}
		for(k = N - 1; k > 0; k--){
			mt[i] = (mt[i] ^ ((mt[i - 1] ^ (mt[i - 1] >>> 30)) * MAGIC_FACTOR3)) - i;
			i++;
			if(i >= N){
				mt[0] = mt[N - 1];
				i = 1;
			}
		}
		mt[0] = UPPER_MASK;
	}

	@Override
	protected int next(int bits){
		int y, kk;
		if(mtIndex >= N){
			for(kk = 0; kk < N - M; kk++){
				y = (mt[kk] & UPPER_MASK) | (mt[kk + 1] & LOWER_MASK);
				mt[kk] = mt[kk + M] ^ (y >>> 1) ^ MAGIC[y & 0x1];
			}
			for(; kk < N - 1; kk++){
				y = (mt[kk] & UPPER_MASK) | (mt[kk + 1] & LOWER_MASK);
				mt[kk] = mt[kk + (M - N)] ^ (y >>> 1) ^ MAGIC[y & 0x1];
			}
			y = (mt[N - 1] & UPPER_MASK) | (mt[0] & LOWER_MASK);
			mt[N - 1] = mt[M - 1] ^ (y >>> 1) ^ MAGIC[y & 0x1];

			mtIndex = 0;
		}

		y = mt[mtIndex++];

		// Tempering
		y ^= (y >>> 11);
		y ^= (y << 7) & MAGIC_MASK1;
		y ^= (y << 15) & MAGIC_MASK2;
		y ^= (y >>> 18);

		return(y >>> (32 - bits));
	}

	public void setValues(long seed){
		setSeed(new int[] { (int) seed });
	}

	//java doesn't support unsigned types, therefore the unsigned int32 is represented as long
	//this is equivalent to the original output form the version written in C
	public long nextUnsignedInt32(){
		return(next(32) & 0x00000000ffffffffL);
	}
}