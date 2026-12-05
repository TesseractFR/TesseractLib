package onl.tesseract.lib.translation;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class LanguageLoader {

    private static final File TRANSLATIONS_FOLDER = new File("translations");

    /**
     * Classe utilitaire : pas d'instance.
     */
    private LanguageLoader() {
    }

    /**
     * Télécharge les fichiers manquants puis lit tous les fichiers de traduction présents sur le disque.
     *
     * @param repoBaseUrl URL de base du dépôt de traductions
     * @param listModule  noms des modules (un fichier {@code <module>.yml} par locale)
     * @return les traductions lues, par locale
     */
    public static Map<Locale, Map<String, String>> loadLanguages(String repoBaseUrl, List<String> listModule) {
        TRANSLATIONS_FOLDER.mkdirs();
        ensureLanguagesDownloaded(repoBaseUrl, listModule);
        return readLanguageFiles();
    }

    /**
     * Supprime le dossier des traductions, retélécharge tous les fichiers puis les relit.
     *
     * @param repoBaseUrl URL de base du dépôt de traductions
     * @param listModule  noms des modules à télécharger
     * @return les traductions lues, par locale
     */
    public static Map<Locale, Map<String, String>> redownloadLanguages(String repoBaseUrl, List<String> listModule) {
        if (TRANSLATIONS_FOLDER.exists()) {
            deleteRecursively(TRANSLATIONS_FOLDER);
        }
        return loadLanguages(repoBaseUrl, listModule);
    }

    /**
     * Supprime un fichier ou un dossier avec tout son contenu. Une erreur est seulement signalée sur la sortie d'erreur.
     *
     * @param file fichier ou dossier à supprimer
     */
    private static void deleteRecursively(File file) {
        if (!file.exists()) {
            return;
        }
        try {
            Files.walkFileTree(file.toPath(), new SimpleFileVisitor<>() {
                /**
                 * Supprime chaque fichier rencontré pendant le parcours.
                 */
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                /**
                 * Supprime le dossier une fois son contenu supprimé.
                 */
                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            System.err.println("Failed to delete directory " + file.getPath() + ": " + e.getMessage());
        }
    }

    /**
     * Télécharge, pour chaque locale et chaque module, le fichier YAML s'il n'existe pas encore sur le disque.
     *
     * @param repoBaseUrl URL de base du dépôt de traductions
     * @param listModule  noms des modules à télécharger
     */
    private static void ensureLanguagesDownloaded(String repoBaseUrl, List<String> listModule) {
        List<Locale> locales = List.of(Locale.FRANCE, Locale.US);
        for (Locale locale : locales) {
            File localeFolder = new File(TRANSLATIONS_FOLDER, locale.toLanguageTag());
            if (!localeFolder.exists()) {
                localeFolder.mkdirs();
            }
            for (String module : listModule) {
                File moduleFile = new File(localeFolder, module + ".yml");
                if (!moduleFile.exists()) {
                    downloadTranslationFile(repoBaseUrl, module, locale, moduleFile);
                }
            }
        }
    }

    /**
     * Télécharge un fichier de traduction ({@code <repo>/<locale>/<module>.yml}) et l'écrit à l'emplacement donné.
     *
     * @param repoBaseUrl URL de base du dépôt de traductions
     * @param module      nom du module
     * @param locale      locale du fichier
     * @param targetFile  fichier de destination (écrasé s'il existe)
     */
    private static void downloadTranslationFile(String repoBaseUrl, String module, Locale locale, File targetFile) {
        String url = repoBaseUrl + "/" + locale.toLanguageTag() + "/" + module + ".yml";
        try (InputStream inputStream = URI.create(url).toURL().openStream()) {
            Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("Failed to download translation file from " + url + ": " + e.getMessage());
        }
    }

    /**
     * Lit chaque sous-dossier de locale et aplatit tous ses fichiers YAML dans une seule map
     * {@code "chemin.de.la.cle" -> "texte MiniMessage"}. Les sections ne sont pas gardées, seulement les textes.
     *
     * @return une map de textes par locale (vide si le dossier n'existe pas)
     */
    private static Map<Locale, Map<String, String>> readLanguageFiles() {
        Map<Locale, Map<String, String>> result = new HashMap<>();

        File[] localeDirs = TRANSLATIONS_FOLDER.listFiles(File::isDirectory);
        if (localeDirs == null) {
            return Collections.emptyMap();
        }

        for (File localeDir : localeDirs) {
            Locale locale = Locale.forLanguageTag(localeDir.getName());
            Map<String, String> texts = new HashMap<>();

            File[] ymlFiles = localeDir.listFiles(file -> file.isFile() && file.getName().endsWith(".yml"));
            if (ymlFiles == null) {
                continue;
            }

            for (File file : ymlFiles) {
                try {
                    YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                    for (String key : config.getKeys(true)) {
                        String text = config.isConfigurationSection(key) ? null : config.getString(key);
                        if (text != null) {
                            texts.put(key, text);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Failed to load YAML file: " + file.getPath());
                }
            }

            result.put(locale, texts);
        }

        return result;
    }
}
