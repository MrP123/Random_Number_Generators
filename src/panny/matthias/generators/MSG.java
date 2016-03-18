package panny.matthias.generators;

import java.math.BigInteger;
import java.util.Random;

public class MSG extends Random{ 			//John von Neumann 1946
	private static final long serialVersionUID = 1L;

	private int digits;
	private long x;

	public MSG(long x){
		setValues(x);
	}

	public MSG(){
		this(57);
	}

	public long next(){
		BigInteger x2 = new BigInteger(String.valueOf(x)).multiply(new BigInteger(String.valueOf(x)));
		x = extractDigits(x2, "%0" + (2 * digits) + "d");
		return x;
	}

	private long extractDigits(BigInteger num, String format){
		String numString = String.format(format, num);
		int length = numString.length();

		int start = (length - digits) / 2;
		String middle = numString.substring(start, start + digits);

		return Long.valueOf(middle);
	}

	public void setValues(long x){
		this.x = x;
		this.digits = Long.toString(x).length();
	}

}
