package darrought66.buttongen;

import java.awt.Color;

/**
 * a button has two colors that fade together. there are also text and border colors. create your own favorites as
 * static fields for later use in your web pages.
 */
public class ButtonColors {

    // RED GREEN BLUE triplets.

	private int text_R;
	private int text_G;
	private int text_B;

	private int uppr_R;
	private int uppr_G;
	private int uppr_B;
	
	private int lowr_R;
	private int lowr_G;
	private int lowr_B;
	
	private int brdr_R;
	private int brdr_G;
	private int brdr_B;

    /**
     * I use this for a unpressed button.
     */
	public static final ButtonColors SILVER = new ButtonColors(
			0xBF, 0x72, 0x26,
			0xD7, 0xD7, 0xD7,
			0xF0, 0xF0, 0xF0,
			0x00, 0x00, 0xFF);

    /**
     * I use this for a pressed button.
     */
	public static final ButtonColors GOLDEN = new ButtonColors(
			0xBF, 0x72, 0x26,
			0xFF, 0xD9, 0x73,
			0xFF, 0xF9, 0x93, 
			0x55, 0x55, 0x55);

    /**
     * create colors as static values.
     */
	private ButtonColors(
			int text_R, int text_G, int text_B, 
			int uppr_R, int uppr_G, int uppr_B, 
			int lowr_R, int lowr_G, int lowr_B, 
			int brdr_R, int brdr_G, int brdr_B) {

		this.text_R = text_R;
		this.text_G = text_G;
		this.text_B = text_B;
		this.uppr_R = uppr_R;
		this.uppr_G = uppr_G;
		this.uppr_B = uppr_B;
		this.lowr_R = lowr_R;
		this.lowr_G = lowr_G;
		this.lowr_B = lowr_B;
		this.brdr_R = brdr_R;
		this.brdr_G = brdr_G;
		this.brdr_B = brdr_B;
		
		return;
	}

    /**
     * gets color for text. parameters are for grading the color.
     */
	public Color getText(int R, int G, int B) {
		return new Color(text_R + R, text_G + G, text_B + B);
	}

    /**
     * gets upper color. parameters are for grading the color.
     */
	public Color getUpperSurface(int R, int G, int B) {
		return new Color(uppr_R + R, uppr_G + G, uppr_B + B);
	}

    /**
     * gets upper color. parameters are for grading the color.
     */
	public Color getLowerSurface(int R, int G, int B) {
		return new Color(lowr_R + R, lowr_G + G, lowr_B + B);
	}

    /**
     * gets border color. parameters are for grading the color.
     */
	public Color getBorder(int R, int G, int B) {
		return new Color(brdr_R + R, brdr_G + G, brdr_B + B);
	}
}