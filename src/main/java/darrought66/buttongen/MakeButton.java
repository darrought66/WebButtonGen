package darrought66.buttongen;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.imageio.ImageIO;

/**
 *
 */
public class MakeButton {

	/**
	 * Generates GIF buttons and JS script for a web app. List button names in omponentNames array. Set imageFolder to
     * the path of the image folder.  Script will go to stdout or will merge with an existing script file.
	 * 
	 * Margins, colors and fonts are hard coded.
	 * 
	 * component names are camel format and used for file names and script keys. Labels are what appears on the button
     * image. Labels match their component  names except spaces are inserted before each capital letter.
	 * 
	 * SAMPLE CONFIG FILE:
	 * 
	 * image.folder.path=C\:\\workspace50\\CodeGeneration\\images
	 * 
	 * FILE or STDOUT
	 * scripts.target=STDOUT 
	 * script.file.path=C\:\\workspace50\\CodeGeneration\\scripts\\buttons.js
	 * 
	 * provide button name in camel notation. file name is button name plus  extension. button label is derived from
     * button name. program will insert spaces on button label.
	 * button.1=Save 
	 * button.2=Cancel 
	 * button.3=Undo
	 * 
	 * this optional property, if present, makes all buttons the same width.
	 * button.width=84
	 * 
	 */
	public static void main(String[] args) {

		try {
			String propsfile = readConsole("Path to properties file: ");
			AppProperties.init(propsfile);

			File imageFolder = new File(AppProperties.getImageFolderPath());
			File scriptFile = new File(AppProperties.getScriptFilePath());

            // if this property is FILE then write script to a file. otherwise write script to console.
			boolean writeDirectlyToScriptFile = AppProperties.getScriptsTarget().equals("FILE");
			List<String> componentNames = AppProperties.getButtonNames();

			System.out.println("IMAGE FOLDER: " + imageFolder.getCanonicalPath());
			System.out.println("SCRIPT TARGET: " + (writeDirectlyToScriptFile ? scriptFile.getCanonicalPath() : "STDOUT"));

			for (String componentName : componentNames) {
				System.out.println("BUTTON: " + componentName);
			}

			String proceed = readConsole("Press 'y' to proceed or any other key to cancel: ");
			if (!proceed.equalsIgnoreCase("Y")) {
				System.out.println("ACTION CANCELLED");
				return;
			}

			List<ScriptEntry> scriptEntries = new ArrayList<ScriptEntry>();
			if (writeDirectlyToScriptFile) {
				scriptEntries = readScript(scriptFile);
			}

			Collections.sort(componentNames);
			Font font = new Font(Font.DIALOG, Font.BOLD, 10);

			for (String componentName : componentNames) {
				String label = toLabel(componentName);

				writeButtonImage(new File(imageFolder, componentName + "ButtonDown.gif"), label, font, AppProperties.getButtonWidth(), ButtonColors.GOLDEN);
				Rectangle imageSize = writeButtonImage(new File(imageFolder, componentName + "ButtonUp.gif"), label, font, AppProperties.getButtonWidth(), ButtonColors.SILVER);

				if (writeDirectlyToScriptFile) {
					ByteArrayOutputStream buffer = new ByteArrayOutputStream();
					PrintStream out = new PrintStream(buffer);
					generateScriptEntry(componentName, imageSize, out);
					buffer.flush();
					buffer.close();
					ScriptEntry scriptEntry = new ScriptEntry(componentName);
					scriptEntries.add(scriptEntry);
					scriptEntry.entry = buffer.toString();

				} else {
					generateScriptEntry(componentName, imageSize, System.out);
				}
			}

			if (writeDirectlyToScriptFile) {
				Collections.sort(scriptEntries);
				writeScript(scriptFile, scriptEntries);
			}

		} catch (Exception exc) {
			exc.printStackTrace();
		}

		return;
	}

    /**
     * read from the console.
     */
	private static String readConsole(String prompt) {

		System.out.print(prompt);

		try {
			byte[] usersInput = new byte[1000];
			int count = System.in.read(usersInput);
			return new String(usersInput, 0, count).trim();

		} catch (Exception exc) {
			exc.printStackTrace();
		}

		return null;
	}

	/**
	 * writes the script file from an array of script entries.
	 */
	public static void writeScript(File scriptFile, List<ScriptEntry> scriptEntries) throws Exception {

		PrintWriter out = new PrintWriter(new FileWriter(scriptFile));

		try {
			out.print("var imageLibrary = new Array();\n\n");

			for (ScriptEntry scriptEntry : scriptEntries) {
				out.print(scriptEntry.entry);
			}

			out.print("function loadImage(element,image) {\n");
			out.print("\telement.src = imageLibrary[image].src;\n");
			out.print("}\n");

		} finally {
			out.flush();
			out.close();
		}

		return;
	}

	/**
	 * reads the script file into an array of script entries.
	 */
	public static List<ScriptEntry> readScript(File scriptFile) throws Exception {

		if (!scriptFile.exists())
			scriptFile.createNewFile();

		List<ScriptEntry> scriptEntries = new ArrayList<ScriptEntry>();
		BufferedReader in = new BufferedReader(new FileReader(scriptFile));
		String t = null;
		ScriptEntry scriptEntry = null;

		try {
			while ((t = in.readLine()) != null) {

				if (t.startsWith("// *** ") && t.endsWith(" ***")) {
					int i0 = t.indexOf("// *** ") + "// *** ".length();
					int i1 = t.lastIndexOf(" ***");
					String componentName = t.substring(i0, i1);
					scriptEntry = new ScriptEntry(componentName);
					scriptEntries.add(scriptEntry);
					scriptEntry.entry = t + "\n";

				} else if (t.trim().equals("")) {
					if (scriptEntry != null)
						scriptEntry.entry = scriptEntry.entry + "\n";
					scriptEntry = null;

				} else {
					if (scriptEntry != null)
						scriptEntry.entry = scriptEntry.entry + t + "\n";
				}
			}

		} finally {
			in.close();
		}

		return scriptEntries;
	}

    /**
     * one entry in a button script. the script has buttons in alphabetical order, hence must make it comparable.
     */
	public static class ScriptEntry implements Comparable<ScriptEntry> {
		public String entry;
		public String componentName;

		public ScriptEntry(String componentName) {
			super();
			this.componentName = componentName;
		}

		public int compareTo(ScriptEntry other) {
			return componentName.compareTo(other.componentName);
		}

		public int hashCode() {
			return componentName.hashCode();
		}

		public boolean equals(Object obj) {
			ScriptEntry other = (ScriptEntry) obj;
			return componentName.equals(other.componentName);
		}

		public String getEntry() {
			return entry;
		}

		public void setEntry(String entry) {
			this.entry = entry;
		}

		public String getComponentName() {
			return componentName;
		}
	}

	/**
	 * generates an entry for one button.
	 */
	public static void generateScriptEntry(String componentName, Rectangle imageSize, PrintStream out) {

		out.println("// *** " + componentName + " ***");
		out.println("imageLibrary[\"" + componentName + "ButtonUp\"] = new Image(" + imageSize.height + "," + imageSize.width + ");");
		out.println("imageLibrary[\"" + componentName + "ButtonUp\"].src = \"images/" + componentName + "ButtonUp.gif\";");
		out.println("imageLibrary[\"" + componentName + "ButtonDown\"] = new Image(" + imageSize.height + "," + imageSize.width + ");");
		out.println("imageLibrary[\"" + componentName + "ButtonDown\"].src = \"images/" + componentName + "ButtonDown.gif\";");
		out.println("");

		return;
	}

	/**
	 * component names are camel format and used for file names and script keys. Labels are what appears on the button
     * image. Labels match thier component names except spaces are inserted before each capital letter.
	 */
	public static String toComponentName(String label) {

		StringBuffer componentName = new StringBuffer(label);
		for (int i = 0; i < componentName.length(); i++) {
			if (componentName.charAt(i) == ' ') {
				componentName.deleteCharAt(i);
				i--;
			}
		}

		return componentName.toString();
	}

	/**
	 * component names are camel format and used for file names and script keys. Labels are what appears on the button
     * image. Labels match thier component names except spaces are inserted before each capital letter.
	 */
	public static String toLabel(String componentName) {

		StringBuffer label = new StringBuffer(componentName);
		for (int i = 1; i < label.length(); i++) {
			if (Character.isLowerCase(label.charAt(i - 1)) && Character.isUpperCase(label.charAt(i))) {
				label.insert(i, ' ');
			}
		}

		return label.toString();
	}

    /**
     * create an image for use as a button.
     */
	public static Rectangle writeButtonImage(File imageFile, String label, Font font, Integer specifiedButtonWidth, ButtonColors colors) throws Exception {

		// use the length of 2/3 of a space as vertical padding
		int vertPadding = getStringBounds(" ", font).width / 2;

		// use the length of two spaces as horizonal padding
		int horizPadding = 2 * getStringBounds(" ", font).width;

		Rectangle imageSize = new Rectangle();
		Rectangle stringSize = getStringBounds(label, font);
		imageSize.width = stringSize.width + 2 * horizPadding;
		imageSize.height = stringSize.height + 2 * vertPadding;

		if (specifiedButtonWidth != null) {
			horizPadding = (specifiedButtonWidth - stringSize.width) / 2;
			imageSize.width = specifiedButtonWidth;
		}

		BufferedImage image = new BufferedImage(imageSize.width, imageSize.height, BufferedImage.TYPE_4BYTE_ABGR);
		Graphics2D graphics2 = image.createGraphics();

		graphics2.setFont(font);
		graphics2.setBackground(Color.WHITE);
		graphics2.setColor(Color.WHITE);
		graphics2.fillRect(0, 0, imageSize.width, imageSize.height);

		for (int i = 0; i < imageSize.height / 2; i++) {

			// i is distance from border. button is drawn as a sequence of nested rectangles.

			//drawing upper surface from upper border down.
			if (i == 0) {
				// dark grey border
				graphics2.setColor(colors.getBorder(0, 0, 0));
				drawTopRightCorner(graphics2, i, imageSize.width, imageSize.height);
			} else {
				// light is from below and this is the upper surface so this would be dark and getting lighter.
				graphics2.setColor(colors.getUpperSurface(0, i, i));
				drawTopRightCorner(graphics2, i, imageSize.width, imageSize.height);
			}

			// drawing lower surface from lower border up.
			if (i == 0) {
				// dark grey border
				graphics2.setColor(colors.getBorder(0, 0, 0));
				drawBottomLeftCorner(graphics2, i, imageSize.width, imageSize.height);
			} else {
				// light is from below and this is the lower surface so this would be light and getting darker.
				graphics2.setColor(colors.getLowerSurface(-i, -i, -i));
				drawBottomLeftCorner(graphics2, i, imageSize.width, imageSize.height);
			}
		}

		// center the text on the button. to do this calculate the baseline as height as half of the image plus half of
        // the ascent  (height letters from baseline to top). If the font has a descent (area below the baseline) push
        // the text up by half of it.
		
		int baseline = (imageSize.height + graphics2.getFontMetrics(font).getAscent() - graphics2.getFontMetrics(font).getDescent()) / 2;
		graphics2.setColor(colors.getText(0, 0, 0));
		graphics2.drawString(label, horizPadding, baseline);

		ImageIO.write(image, "gif", imageFile);

		return imageSize;
	}

	/**
	 * draws the top and right borders of a rectangle.
	 */
	public static void drawTopRightCorner(Graphics2D graphics2, int margin, int imageWidth, int imageHeight) {

		graphics2.drawLine(margin, margin, margin, imageHeight - margin - 1);
		graphics2.drawLine(margin, margin, imageWidth - margin - 1, margin);

		return;
	}

	/**
	 * draws the bottom and left borders of a rectangle.
	 */
	public static void drawBottomLeftCorner(Graphics2D graphics2, int margin, int imageWidth, int imageHeight) {

		graphics2.drawLine(margin, imageHeight - margin - 1, imageWidth - margin - 1, imageHeight - margin - 1);
		graphics2.drawLine(imageWidth - margin - 1, margin, imageWidth - margin - 1, imageHeight - margin - 1);

		return;
	}

	/**
	 * returns the rectangle that a given statement will occupy. this is system dependent, even when the same text
     * and font is used.
	 */
	public static Rectangle getStringBounds(String text, Font font) {
		return font.getStringBounds(text, 0, text.length(), new FontRenderContext(new AffineTransform(), false, false)).getBounds();
	}
}
