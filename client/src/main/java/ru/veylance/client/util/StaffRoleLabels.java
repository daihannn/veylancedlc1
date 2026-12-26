package ru.veylance.client.util;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class StaffRoleLabels {
    private static final Pattern FORMATTING;
    private static final Pattern NON_WORD;
    private static final List ROLE_LABELS;

    private StaffRoleLabels() {
    }

    public static String detect(String playerName, String prefix, String suffix, String displayName) {
        String obj = stripFormatting(prefix) + " " + stripFormatting(suffix);
        if (displayName != null && !displayName.isBlank()) {
            String obj2 = stripFormatting(displayName);
            Matcher matcher2 = Pattern.compile("(?iu)" + Pattern.quote(playerName)).matcher(obj2);
            int i = -1;

            int i2;
            for (i2 = -1; matcher2.find(); i2 = matcher2.end()) {
                i = matcher2.start();
            }

            String obj3 = i < 0 ? obj2 : obj2.substring(0, i) + obj2.substring(i2);
            obj = obj + " " + stripFormatting(obj3);
        }

        String obj4 = " " + normalize(obj) + " ";

        for (String str : (Iterable<String>)(Object)(ROLE_LABELS)) {
            if (obj4.contains(" " + str + " ")) {
                return str;
            }
        }

        String obj5 = obj4.replace("+", " ").replaceAll(" +", " ");

        for (String str2 : (Iterable<String>)(Object)(ROLE_LABELS)) {
            if (obj5.contains(" " + str2 + " ")) {
                return str2;
            }
        }

        return "";
    }

    private static String normalize(String text) {
        return NON_WORD.matcher(Normalizer.normalize(stripFormatting(text), Form.NFKC).toLowerCase(Locale.ROOT).replace('ё', 'е')).replaceAll(" ").strip();
    }

    private static String stripFormatting(String text) {
        return text == null ? "" : FORMATTING.matcher(text).replaceAll("").strip();
    }

    private static Function<String, String> resolveFunction80() {
        return ((Function)((_p0) -> StaffRoleLabels.readValue899((String)_p0)));
    }

    private static ToIntFunction resolveToIntFunction3() {
        return ((ToIntFunction)((_p0) -> ((String)_p0).length()));
    }

    public static String readValue899(String str) {
        return normalize(str);
    }

    static {
        Pattern formatting = Pattern.compile("(?i)§(?:#[0-9a-f]{6}|[0-9a-fk-orx])");
        FORMATTING = formatting;
        Pattern nonWord = Pattern.compile("[^\\p{L}\\p{N}+]+");
        NON_WORD = nonWord;
        Stream stream2 = Arrays.stream(
            "мл сотрудник|ст сотрудник|младший сотрудник|старший сотрудник|мл модератор|ст модератор|гл модератор|мл администратор|ст администратор|гл администратор|главный администратор|мл админ|ст админ|гл админ|тех админ|мл модер|ст модер|гл модер|мл хелпер|ст хелпер|ml admin|sr admin|ml mod|sr mod|ml moder|ml helper|sr helper|junior helper|senior helper|junior moderator|senior moderator|junior admin|senior admin|head admin|head moderator|chief admin|tech admin|сотрудник|персонал|администратор|админ|модератор|модер|хелпер|помощник|куратор|стажёр|стажер|поддержка|разработчик|создатель|владелец|основатель|сооснователь|проверяющий|staff|helper|moderator|moder|mod|admin|administrator|curator|trainee|support|developer|dev|owner|coowner|founder"
                .split("\\|")
        );
        Function function = resolveFunction80();
        Stream stream3 = stream2.map(function);
        Stream stream4 = stream3.distinct();
        Comparator comparator = Comparator.comparingInt(resolveToIntFunction3());
        Comparator comparator2 = comparator.reversed();
        List roleLabels = stream4.sorted(comparator2).toList();
        ROLE_LABELS = roleLabels;
    }

}
