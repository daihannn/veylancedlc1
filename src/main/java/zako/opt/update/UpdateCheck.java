package zako.opt.update;

import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Generated;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;
import zako.opt.ZakoOptions;
import zako.opt.feature.Features;

public final class UpdateCheck {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final String REPO = "3ako/ZakoOpt";
    private static final URI DOWNLOAD = URI.create("https://github.com/3ako/ZakoOpt/releases/latest");
    private static boolean started;
    private static volatile String latest;
    private static boolean shown;

    public static void start() {
        if (Features.UPDATE_CHECK.value && !started) {
            started = true;
            fetch();
        }
    }

    public static void offer(Screen title) {
        if (latest != null && !shown) {
            shown = true;
            UpdateUi.setScreen(
                new ConfirmLinkScreen(
                    makeBooleanConsumer3(title),
                    Component.translatable("zakoopt.update.title", latest),
                    Component.translatable("zakoopt.update.message", ZakoOptions.VERSION),
                    DOWNLOAD,
                    Component.translatable("zakoopt.update.later"),
                    true
                )
            );
        }
    }

    private static void fetch() {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.github.com/repos/3ako/ZakoOpt/releases/latest"))
            .timeout(Duration.ofSeconds(5L))
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "ZakoOpt/" + ZakoOptions.VERSION)
            .build();
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5L))
            .build()
            .sendAsync(request, BodyHandlers.ofString())
            .thenAccept(((Consumer)((_p0) -> { UpdateCheck.lmb_fetch_0((HttpResponse)_p0); })))
            .exceptionally(((Function)((_p0) -> UpdateCheck.lmb_fetch_1((Throwable)_p0))));
    }

    @Generated
    private UpdateCheck() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Void lmb_fetch_1(Throwable e) {
        log.debug("Update check failed", e);
        return null;
    }

    private static void lmb_fetch_0(HttpResponse response) {
        try {
            if (response.statusCode() != 200) {
                log.debug("Update check: HTTP {}", response.statusCode());
            } else {
                String tag = JsonParser.parseString((String)response.body()).getAsJsonObject().get("tag_name").getAsString();
                if (Versions.offered(tag, ZakoOptions.VERSION)) {
                    latest = tag;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void lmb_offer_0(Screen title, boolean open) {
        if (open) {
            UpdateUi.open(DOWNLOAD);
        }

        UpdateUi.setScreen(title);
    }

    public static BooleanConsumer makeBooleanConsumer3(Screen screen) {
        return (_p0) -> { UpdateCheck.lmb_offer_0(screen, _p0); };
    }

}
