package onl.tesseract.lib.translation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageManagerTest {

    private static final Locale FR_FR = Locale.forLanguageTag("fr-FR");
    private static final Locale EN_US = Locale.forLanguageTag("en-US");

    private final Map<UUID, Locale> playerLocales = new HashMap<>();

    private enum TestEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    @BeforeEach
    void setUp() {
        playerLocales.clear();
        // Pas d'init() ici : il téléchargerait les fichiers. On configure les composants à la main.
        LanguageManager.setDefaultLocale(Locale.FRANCE);
        LanguageManager.players().setRepository(new PlayerLocaleRepository() {
            @Override
            public Locale getLocale(UUID player) {
                return playerLocales.getOrDefault(player, Locale.FRENCH);
            }

            @Override
            public void setLocale(UUID player, Locale locale) {
                playerLocales.put(player, locale);
            }
        });

        Map<String, String> fr = Map.of(
                "greet", "Bonjour <name> !",
                "legacy", "Bonjour %name% !",
                "colored", "<red>Rouge</red>",
                "value", "Valeur : <enum>",
                "testenum.FIRST_VALUE", "<b>première</b>",
                "only.fr", "seulement en français");

        Map<String, String> en = Map.of("greet", "Hello <name>!");

        LanguageManager.replaceLanguages(Map.of(FR_FR, fr, EN_US, en));
    }

    @AfterEach
    void tearDown() {
        LanguageManager.replaceLanguages(Map.of());
    }

    private static String plain(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    @Test
    void testMiniMessageParsed() {
        Component result = LanguageManager.get("colored", FR_FR);
        assertEquals("Rouge", plain(result));
        assertTrue(hasColor(result, NamedTextColor.RED));
    }

    private static boolean hasColor(Component component, NamedTextColor color) {
        if (color.equals(component.color())) {
            return true;
        }
        return component.children().stream().anyMatch(child -> hasColor(child, color));
    }

    @Test
    void testParameterInterpolation() {
        UUID playerId = UUID.randomUUID();
        assertEquals("Bonjour Alice !", plain(LanguageManager.get("greet", Map.of("name", "Alice"), playerId)));
    }

    @Test
    void testLegacyPercentPlaceholder() {
        assertEquals("Bonjour Alice !", plain(LanguageManager.get("legacy", Map.of("name", "Alice"), FR_FR)));
    }

    @Test
    void testStringParameterIsNotParsed() {
        Component result = LanguageManager.get("greet", Map.of("name", "<red>Alice"), FR_FR);
        assertEquals("Bonjour <red>Alice !", plain(result));
    }

    @Test
    void testComponentParameter() {
        Component name = Component.text("Bob", NamedTextColor.GOLD);
        assertEquals("Bonjour Bob !", plain(LanguageManager.get("greet", Map.of("name", name), FR_FR)));
    }

    @Test
    void testEnumParameterTranslated() {
        assertEquals("Valeur : première", plain(LanguageManager.get("value", Map.of("enum", TestEnum.FIRST_VALUE), FR_FR)));
    }

    @Test
    void testEnumParameterWithoutTranslation() {
        assertEquals("Valeur : SECOND_VALUE", plain(LanguageManager.get("value", Map.of("enum", TestEnum.SECOND_VALUE), FR_FR)));
    }

    @Test
    void testOtherCountryDoesNotMatch() {
        // en-GB n'est pas chargé : repli sur la locale par défaut (fr-FR), pas sur en-US
        assertEquals("Bonjour Alice !", plain(LanguageManager.get("greet", Map.of("name", "Alice"), Locale.UK)));
    }

    @Test
    void testDefaultLocaleFallback() {
        assertEquals("seulement en français", plain(LanguageManager.get("only.fr", EN_US)));
    }

    @Test
    void testMissingKeyReturnsKey() {
        assertEquals("missing.key", plain(LanguageManager.get("missing.key", FR_FR)));
        assertEquals("missing.key", LanguageManager.getRaw("missing.key", FR_FR));
    }

    @Test
    void testReplaceLanguagesDropsRemovedLocales() {
        assertTrue(LanguageManager.getAvailableLocales().contains(EN_US));
        LanguageManager.replaceLanguages(Map.of(FR_FR, Map.of()));
        assertFalse(LanguageManager.getAvailableLocales().contains(EN_US));
        assertThrows(UnsupportedOperationException.class, () -> LanguageManager.getLanguages().clear());
    }

    @Test
    void testPlayerLocaleRepository() {
        UUID playerId = UUID.randomUUID();
        assertEquals(Locale.FRENCH, LanguageManager.getPlayerLocale(playerId));

        LanguageManager.setLocale(Locale.ENGLISH, playerId);
        assertEquals(Locale.ENGLISH, LanguageManager.getPlayerLocale(playerId));
    }
}
