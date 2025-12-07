package jp.logware.schedule.common;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import javax.servlet.ServletContext;

public class SystemUtility {
	/**
	 * system.propertiesの読み込み
	 * @param path
	 * @return
	 */
	public static Properties getProperties(ServletContext context) {
		String path = context.getRealPath("/WEB-INF/system.properties");

		InputStream in = null;
		Properties prop = null;
		try {
			in = new FileInputStream(path);
			prop = new Properties();
			prop.load(in);

		} catch (FileNotFoundException e) {
			e.printStackTrace();

		} catch (IOException e) {
			e.printStackTrace();

		} finally {
			try {
				in.close();
			} catch (Exception e) {
			}
		}

		return prop;
	}
}
