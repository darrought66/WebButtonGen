package darrought66.buttongen;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * reads properties file and provides values to application.
 */
public class AppProperties {

	public static AppProperties singleton = new AppProperties();

	private Properties properties = null;
	private long loadts = 0;
	private String propertiesFileName = null;

    /**
     * initialize with the path to a file.
     */
	public static void init(String propertiesFileName) {
		singleton.propertiesFileName = propertiesFileName;
	}

    /**
     * make class a singleton with private constructor.
     */
	private AppProperties() {
		return;
	}

    /**
     * read the properties file. will silently return if properties file has not changed.
     */
	private String read(String key) {

		try {

			File file = new File(propertiesFileName);

            // reject read calls if the properties file has not change since last read.
			if (properties != null && file.lastModified() <= loadts) {
				;

			} else {
				InputStream inputStream = new FileInputStream(file);
				properties = new Properties();
				properties.load(inputStream);
				loadts = new Date().getTime();
				inputStream.close();
			}

			String value = properties.getProperty(key);
			
			if(value != null)
				value = value.trim();
			
			return value;
		} catch (Exception exc) {
			throw new RuntimeException(exc);
		}
	}

    /**
     * optional property, if present, makes all buttons the same width.
     */
	public static Integer getButtonWidth() {
		String t = singleton.read("button.width");
		if (t == null)
			return null;
		return Integer.parseInt(t);
	}

    /**
     * path to the image folder.
     */
	public static String getImageFolderPath() {
		return singleton.read("image.folder.path");
	}

    /**
     * FILE or STDOUT, controls location for script output.
     */
	public static String getScriptsTarget() {
		return singleton.read("scripts.target");
	}

    /**
     * path to the script file.
     */
	public static String getScriptFilePath() {
		return singleton.read("script.file.path");
	}

    /**
     * provide button name in camel notation. file name is button name plus  extension. button label is derived from
     * button name. program will insert spaces on button label.
     */
	public static List<String> getButtonNames() {

		List<String> buttonNames = new ArrayList<>();

		int i = 1;
		String t = singleton.read("button." + i);

		while (t != null) {
			buttonNames.add(t);
			i++;
			t = singleton.read("button." + i);
		}

		return buttonNames;
	}
}
