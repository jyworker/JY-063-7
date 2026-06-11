package code;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

public class LanguageManager {

    public static final String LANG_ZH_CN = "zh_CN";
    public static final String LANG_EN_US = "en_US";
    public static final String LANG_JA_JP = "ja_JP";

    public static final String FONT_ZH = "楷体";
    public static final String FONT_EN = "Arial";
    public static final String FONT_JA = "MS Mincho";

    private static LanguageManager instance;
    private ResourceBundle resourceBundle;
    private String currentLanguage;
    private final List<LanguageChangeListener> listeners;

    private LanguageManager() {
        listeners = new ArrayList<>();
        currentLanguage = LANG_ZH_CN;
        loadBundle(currentLanguage);
    }

    public static synchronized LanguageManager getInstance() {
        if (instance == null) {
            instance = new LanguageManager();
        }
        return instance;
    }

    private void loadBundle(String language) {
        String baseName = "messages";
        Locale locale;
        switch (language) {
            case LANG_EN_US:
                locale = new Locale("en", "US");
                break;
            case LANG_JA_JP:
                locale = new Locale("ja", "JP");
                break;
            case LANG_ZH_CN:
            default:
                locale = new Locale("zh", "CN");
                break;
        }

        String fileName = baseName + "_" + language + ".properties";

        try {
            InputStream stream = getResourceAsStream(fileName);
            if (stream != null) {
                Properties props = new Properties();
                props.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
                resourceBundle = new PropertiesResourceBundle(props);
                stream.close();
                return;
            }
        } catch (Exception ignored) {
        }

        try {
            String path = System.getProperty("user.dir") + File.separator + "src" + File.separator
                    + "code" + File.separator;
            resourceBundle = new Utf8ResourceBundle(baseName, locale, path);
        } catch (Exception e) {
            try {
                String outPath = System.getProperty("user.dir") + File.separator + "out" + File.separator
                        + "production" + File.separator + "code" + File.separator;
                InputStream stream = new FileInputStream(outPath + fileName);
                Properties props = new Properties();
                props.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
                resourceBundle = new PropertiesResourceBundle(props);
                stream.close();
            } catch (IOException ex) {
                try {
                    resourceBundle = ResourceBundle.getBundle(baseName, locale,
                            new UTF8Control());
                } catch (Exception ex2) {
                    resourceBundle = ResourceBundle.getBundle(baseName, locale);
                }
            }
        }
    }

    private InputStream getResourceAsStream(String fileName) {
        InputStream stream = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("code/" + fileName);
        if (stream == null) {
            stream = LanguageManager.class.getResourceAsStream(fileName);
        }
        if (stream == null) {
            stream = LanguageManager.class.getClassLoader()
                    .getResourceAsStream(fileName);
        }
        if (stream == null) {
            stream = LanguageManager.class.getClassLoader()
                    .getResourceAsStream("code/" + fileName);
        }
        return stream;
    }

    private static class UTF8Control extends ResourceBundle.Control {
        @Override
        public ResourceBundle newBundle(String baseName, Locale locale, String format,
                                        ClassLoader loader, boolean reload)
                throws IllegalAccessException, InstantiationException, IOException {
            String bundleName = toBundleName(baseName, locale);
            String resourceName = toResourceName(bundleName, "properties");
            try (InputStream stream = loader.getResourceAsStream(resourceName)) {
                if (stream != null) {
                    Properties props = new Properties();
                    props.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
                    return new PropertiesResourceBundle(props);
                }
            }
            return super.newBundle(baseName, locale, format, loader, reload);
        }
    }

    public void setLanguage(String language) {
        if (!language.equals(currentLanguage)) {
            currentLanguage = language;
            loadBundle(language);
            notifyListeners();
        }
    }

    public String getLanguage() {
        return currentLanguage;
    }

    public String getString(String key) {
        try {
            return resourceBundle.getString(key);
        } catch (MissingResourceException e) {
            return "[" + key + "]";
        }
    }

    public String getString(String key, Object... args) {
        String template = getString(key);
        try {
            return String.format(template, args);
        } catch (Exception e) {
            StringBuilder sb = new StringBuilder(template);
            for (int i = 0; i < args.length; i++) {
                String placeholder = "%" + (i + 1) + "$s";
                int idx = sb.indexOf(placeholder);
                if (idx != -1) {
                    sb.replace(idx, idx + placeholder.length(), String.valueOf(args[i]));
                }
            }
            return sb.toString();
        }
    }

    public Font getFont(int style, int size) {
        String fontName;
        switch (currentLanguage) {
            case LANG_EN_US:
                fontName = FONT_EN;
                break;
            case LANG_JA_JP:
                fontName = FONT_JA;
                break;
            case LANG_ZH_CN:
            default:
                fontName = FONT_ZH;
                break;
        }

        Font font = new Font(fontName, style, size);
        if (!font.getFamily().equals(fontName)) {
            font = getFallbackFont(style, size);
        }
        return font;
    }

    private Font getFallbackFont(int style, int size) {
        String[] fallbacks = {FONT_ZH, "微软雅黑", "SimSun", FONT_EN, "Dialog", Font.SANS_SERIF};
        for (String fallback : fallbacks) {
            Font font = new Font(fallback, style, size);
            if (!font.getFamily().equals("Dialog") || fallback.equals("Dialog")) {
                return font;
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    public Font getFontForText(String text, int style, int size) {
        Font primaryFont = getFont(style, size);
        if (canDisplay(primaryFont, text)) {
            return primaryFont;
        }
        return getFallbackFont(style, size);
    }

    private boolean canDisplay(Font font, String text) {
        if (text == null || text.isEmpty()) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!font.canDisplay(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public void addLanguageChangeListener(LanguageChangeListener listener) {
        listeners.add(listener);
    }

    public void removeLanguageChangeListener(LanguageChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (LanguageChangeListener listener : listeners) {
            listener.onLanguageChanged(currentLanguage);
        }
    }

    public interface LanguageChangeListener {
        void onLanguageChanged(String newLanguage);
    }

    private static class Utf8ResourceBundle extends ResourceBundle {
        private final Properties properties;

        Utf8ResourceBundle(String baseName, Locale locale, String path) throws IOException {
            properties = new Properties();
            String fileName = baseName + "_" + locale.toString() + ".properties";
            try (InputStream stream = new FileInputStream(path + fileName);
                 Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        }

        @Override
        protected Object handleGetObject(String key) {
            return properties.getProperty(key);
        }

        @Override
        public Enumeration<String> getKeys() {
            Set<String> keys = properties.stringPropertyNames();
            return Collections.enumeration(keys);
        }
    }

    private static class PropertiesResourceBundle extends ResourceBundle {
        private final Properties properties;

        PropertiesResourceBundle(Properties properties) {
            this.properties = properties;
        }

        @Override
        protected Object handleGetObject(String key) {
            return properties.getProperty(key);
        }

        @Override
        public Enumeration<String> getKeys() {
            Set<String> keys = properties.stringPropertyNames();
            return Collections.enumeration(keys);
        }
    }
}
