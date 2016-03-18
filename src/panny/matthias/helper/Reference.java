package panny.matthias.helper;

import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import panny.matthias.generators.CMWC;
import panny.matthias.generators.DoomRNG;
import panny.matthias.generators.LinearCongruentialGenerator;
import panny.matthias.generators.MSG;
import panny.matthias.generators.MersenneTwister;
import panny.matthias.generators.XORShift;

public class Reference{

	private Reference(){
	}

	public static final boolean DEBUG = true;

	//width & height must not be changed
	private static final int width = 800;
	private static final int height = 450;
	private static final int centerX = (int) (Toolkit.getDefaultToolkit().getScreenSize().getWidth() / 2) - (width / 2);
	private static final int centerY = (int) (Toolkit.getDefaultToolkit().getScreenSize().getHeight() / 2) - (height / 2);
	public static final Rectangle FRAME_POSITION = new Rectangle(centerX, centerY, width, height);

	public static final String[] GENERATORS = { "Linear Congruential Generator", 
												"Mersenne Twister", 
												"Complimenatry Multiply With Carry", 
												"Lookup-Table", 
												"Middle-Square Generator", 
												"XOR-Shift" };

	public static final Map<String, Random> RNG_NAME_MAP;
	static{
		RNG_NAME_MAP = new HashMap<String, Random>();
		RNG_NAME_MAP.put(GENERATORS[0], new LinearCongruentialGenerator());
		RNG_NAME_MAP.put(GENERATORS[1], new MersenneTwister());
		RNG_NAME_MAP.put(GENERATORS[2], new CMWC());
		RNG_NAME_MAP.put(GENERATORS[3], new DoomRNG());
		RNG_NAME_MAP.put(GENERATORS[4], new MSG());
		RNG_NAME_MAP.put(GENERATORS[5], new XORShift());
	}

	// not used for DoomRNG & MSG
	public static final String[] OUTPUT_TYPES = { "Boolean", "Int", "Long", "Float", "Double" };

	//generator default values
	public static final long IS_RANDOM = -1;
	public static final long SHOULD_CLEAR = -10;
	public static final long SHOULD_NOT_CLEAR = SHOULD_CLEAR - 1;

	//map of default values
	public static final Map<String, long[]> RNG_DEFAULTS_MAP;
	static{
		RNG_DEFAULTS_MAP = new HashMap<String, long[]>();
		RNG_DEFAULTS_MAP.put(GENERATORS[0], new long[] { 25214903917L, 11, 1L << 48, 48, IS_RANDOM }); //mult, inc, mod, bits, seed
		RNG_DEFAULTS_MAP.put(GENERATORS[1], new long[] { 0x123 }); //seed
		RNG_DEFAULTS_MAP.put(GENERATORS[2], new long[] { IS_RANDOM, IS_RANDOM, 64, 987657110L }); //seed, carry, seedAmt, mult
		RNG_DEFAULTS_MAP.put(GENERATORS[3], new long[] { SHOULD_NOT_CLEAR });
		RNG_DEFAULTS_MAP.put(GENERATORS[4], new long[] { 57 }); //seed
		RNG_DEFAULTS_MAP.put(GENERATORS[5], new long[] { IS_RANDOM }); //seed
	}
}
