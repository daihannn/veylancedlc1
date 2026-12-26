package ru.veylance.client.account;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.ClientRuntimeAdapters;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import com.mojang.authlib.services.ProfileResult;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Crypt32Util;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.TracingExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.util.Util;
import ru.veylance.mixin.MinecraftAccessor;
import ru.veylance.mixin.PlayerSocialManagerAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AccountManager {
    public static final AccountManager INSTANCE;
    private static final int count18 = 64;
    private final Path path1;
    private List entries4;
    private List entries5;
    private Set tracked4;
    private final Map table4;
    private String label10;
    private Object state21;
    private Object state22;
    private Object state23;
    private volatile Object state24;
    private volatile String label11;
    private volatile boolean enabled15;
    private long stamp4;
    private Object state25;
    private boolean enabled16;

    private AccountManager(Path path) {
        List obj = List.of();
        this.entries4 = obj;
        List list = List.of();
        this.entries5 = list;
        Set set = Set.of();
        this.tracked4 = set;
        this.table4 = new HashMap();
        this.label10 = "00000000402b5328";
        this.label11 = "";
        this.path1 = path;
        loadImpl(this);
        rebuildAccountsImpl(this);
    }

    public List accounts() {
        return (List)accountsImpl(this);
    }

    public AccountManager.Account active() {
        return (AccountManager.Account)activeImpl(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public long computeKey3() {
        return runStep334(this);
    }

    public boolean check10() {
        return runStep211(this);
    }

    public String clientId() {
        return (String)clientIdImpl(this);
    }

    public AccountManager.Account resolveAccount() {
        return (AccountManager.Account)resolveObject319(this);
    }

    public void process13() {
        Object obj = this;
        Object obj2 = obj;
        if (!((AccountManager)obj).enabled16) {
            ((AccountManager)obj).enabled16 = true;
            if (((AccountManager)obj).state25 != null) {
                for (Object obj3 : (List)accountsImpl(obj)) {
                    AccountManager.Account obj4 = (AccountManager.Account)obj3;
                    Object obj5 = AccountManager.Account.resolveObject249(obj4);
                    Object obj6 = ((AccountManager)obj2).state25;
                    if (((UUID)obj5).equals(obj6)) {
                        Object activeResult = activeImpl(obj2);
                        if (!AccountManager.Account.equalsImpl(obj4, activeResult)) {
                            activateImpl(obj2, obj4);
                            return;
                        }
                    }
                }

                return;
            }
        }
        }

    public boolean check9() {
        Object obj = this;
        execStep319(obj);
        Object activeResult = activeImpl(obj);
        if (activeResult != null && !AccountManager.Account.launcherImpl(activeResult) && ((AccountManager)obj).state21 != null) {
            Object obj2 = ((AccountManager)obj).state21;
            return activateImpl(obj, obj2);
        } else {
            execStep793(obj, "Это аккаунт лаунчера");
            return false;
        }
        }

    public boolean check7(AccountManager.Account account) {
        return runStep31(this, account);
    }

    public boolean check11(AccountManager.Account account) {
        return runStep171(this, account);
    }

    public AccountManager.Account add(String str) {
        return (AccountManager.Account)addImpl(this, str);
    }

    public AccountManager.Account addMicrosoft(MicrosoftAuthentication.Profile profile) {
        return (AccountManager.Account)addMicrosoftImpl(this, profile);
    }

    public boolean check8(List var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = ((List)obj2).size();
        int i2 = ((AccountManager)obj).entries4.size();
        if (i != i2) {
            return false;
        }

        HashSet obj3 = new HashSet((Collection)obj2);
        List list = ((AccountManager)obj).entries4;
        HashSet set = new HashSet(list);
        if (!obj3.equals(set)) {
            return false;
        }

        List obj4 = List.copyOf((Collection)obj2);
        Set set2 = ((AccountManager)obj).tracked4;
        if (!runStep150(obj, obj4, set2)) {
            return false;
        }

        ((AccountManager)obj).entries4 = obj4;
        rebuildAccountsImpl(obj);
        return true;
        }

    public boolean remove(AccountManager.Account account) {
        return removeImpl(this, account);
    }

    public boolean activate(AccountManager.Account account) {
        return activateImpl(this, account);
    }

    public AccountManager.SessionSnapshot resolveSessionSnapshot() {
        return (AccountManager.SessionSnapshot)resolveObject272(this);
    }

    public void process14(AccountManager.SessionSnapshot sessionSnapshot) {
        execStep269(this, sessionSnapshot);
    }

    public void process15(String str) {
        execStep833(this, str);
    }

    public static boolean check12(String str) {
        return runStep149(str);
    }

    public static UUID resolveUUID(String str) {
        return (UUID)resolveObject131(str);
    }

    private void rebuildAccounts() {
        rebuildAccountsImpl(this);
    }

    private void load() {
        loadImpl(this);
    }

    private static boolean lmb_load_0(UUID var0_arg, AccountManager.Account var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return AccountManager.Account.microsoftImpl(obj2) && ((UUID)AccountManager.Account.resolveObject249(obj2)).equals(obj);
        }

    private Boolean lmb_rebuildAccounts_0(AccountManager.Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Set set = ((AccountManager)obj).tracked4;
        Object obj3 = AccountManager.Account.resolveObject249(obj2);
        boolean flag = set.contains(obj3);
        boolean flag2 = !flag;
        return (Boolean)(flag2);
        }

    private static UserProperties lmb_applyMicrosoft_1(UserApiService var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;

        try {
            return (UserProperties)(((UserApiService)obj2).fetchProperties());
        } catch (Throwable failure) {
            if (failure instanceof AuthenticationException authenticationException) {
                return (UserProperties)(UserApiService.OFFLINE_PROPERTIES);
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

        }

    private static ProfileResult lmb_applyMicrosoft_0(Minecraft var0_arg, AccountManager.Account var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        SessionService sessionService2 = ((Minecraft)obj).services().sessionService();
        Object obj3 = AccountManager.Account.resolveObject249(obj2);
        return (ProfileResult)(sessionService2.fetchProfile((UUID)obj3, true));
        }

    private void lmb_signIn_0(MicrosoftAuthentication.Secret var1_arg, Minecraft var2_arg, AccountManager.Account var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;

        try {
            Object obj9 = obj6;
            if (!MicrosoftAuthentication.Secret.freshImpl(obj6)) {
                String obj10 = ((AccountManager)obj5).label10;
                Object refreshTokenResult = MicrosoftAuthentication.Secret.refreshTokenImpl(obj6);
                obj9 = MicrosoftAuthentication.Profile.secretImpl(MicrosoftAuthentication.refresh(obj10, (String)refreshTokenResult));
            }

            MinecraftServicesDiscoveryService obj11 = MinecraftServicesDiscoveryService.create(((Minecraft)obj7).getProxy(), true);
            Object accessTokenResult = MicrosoftAuthentication.Secret.accessTokenImpl(obj9);
            UserApiService userApiService = obj11.createUserApiService((String)accessTokenResult);
            Runnable task = resolveRunnable160(
                (AccountManager)obj5,
                (AccountManager.Account)obj8,
                (MicrosoftAuthentication.Secret)obj9,
                (MicrosoftAuthentication.Secret)obj6,
                (Minecraft)obj7,
                userApiService
            );
            ((Minecraft)obj7).execute(task);
        } catch (Throwable failure) {
            if (failure instanceof MicrosoftAuthentication.AuthException authException) {
                Runnable obj12 = resolveRunnable190((AccountManager)obj, authException);
                ((Minecraft)obj3).execute(obj12);
            } else {
                if (!(failure instanceof RuntimeException runtimeException)) {
                    throw Exceptions.rethrow(failure);
                }

                Runnable obj13 = resolveRunnable48((AccountManager)obj, (AccountManager.Account)obj4);
                ((Minecraft)obj3).execute(obj13);
            }
        }

        }

    private void lmb_signIn_3(AccountManager.Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((AccountManager)obj).state24 = null;
        Object nameResult = AccountManager.Account.nameImpl(obj2);
        String str = ("Не удалось войти в " + nameResult);
        execStep460(obj, str);
        }

    private void lmb_signIn_2(MicrosoftAuthentication.AuthException var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((AccountManager)obj).state24 = null;
        String message = ((MicrosoftAuthentication.AuthException)obj2).getMessage();
        execStep460(obj, message);
        }

    private void lmb_signIn_1(AccountManager.Account var1_arg, MicrosoftAuthentication.Secret var2_arg, MicrosoftAuthentication.Secret var3_arg, Minecraft var4_arg, UserApiService var5_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        Object obj6 = var5_arg;
        ((AccountManager)obj).state24 = null;
        if (((AccountManager)obj).entries4.contains(obj2)) {
            if (obj3 != obj4) {
                Map obj7 = ((AccountManager)obj).table4;
                Object obj8 = AccountManager.Account.resolveObject249(obj2);
                obj7.put(obj8, obj3);
                List list = ((AccountManager)obj).entries4;
                evalCheck73(obj, list);
            }

            if (((Minecraft)obj5).level == null && ((Minecraft)obj5).getConnection() == null) {
                execStep359(obj, obj5, obj2, obj3, obj6);
                Object nameResult = AccountManager.Account.nameImpl(obj2);
                String str = ("Выбран аккаунт: " + nameResult);
                execStep793(obj, str);
                return;
            }

            execStep460(obj, "Для смены аккаунта вернитесь в главное меню");
        }
        }

    private static Runnable resolveRunnable231(AccountManager accountManager, MicrosoftAuthentication.Secret secret, Minecraft mc, AccountManager.Account account) {
        return makeReturn588(accountManager, secret, mc, account);
    }

    private static Supplier<ProfileResult> resolveSupplier76(Minecraft mc, AccountManager.Account account) {
        return makeReturn595(mc, account);
    }

    private static Supplier<UserProperties> resolveSupplier19(UserApiService userApiService) {
        return makeReturn602(userApiService);
    }

    private static Function<AccountManager.Account, Boolean> resolveFunction89(AccountManager accountManager) {
        return makeReturn610(accountManager);
    }

    private static Predicate<AccountManager.Account> resolvePredicate93(UUID uuid) {
        return makeReturn616(uuid);
    }

    private static String buildText35(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static Runnable resolveRunnable160(
        AccountManager accountManager,
        AccountManager.Account account,
        MicrosoftAuthentication.Secret secret,
        MicrosoftAuthentication.Secret secret2,
        Minecraft mc,
        UserApiService userApiService
    ) {
        return makeReturn618(accountManager, account, secret, secret2, mc, userApiService);
    }

    private static Runnable resolveRunnable190(AccountManager accountManager, MicrosoftAuthentication.AuthException authException) {
        return makeReturn619(accountManager, authException);
    }

    private static Runnable resolveRunnable48(AccountManager accountManager, AccountManager.Account account) {
        return makeReturn620(accountManager, account);
    }

    public static Object accountsImpl(Object instance) {
        execStep319(instance);
        return ((AccountManager)instance).entries5;
    }

    public static boolean activateImpl(Object instance, Object obj) {
        execStep319(instance);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && obj != null) {
            if (!((List)accountsImpl(instance)).contains(obj)) {
                Object obj2 = ((AccountManager)instance).state21;
                if (!AccountManager.Account.equalsImpl(obj, obj2)) {
                    return false;
                }
            }

            if (minecraft.level == null && minecraft.getConnection() == null && minecraft.getSingleplayerServer() == null) {
                Object activeResult = activeImpl(instance);
                if (AccountManager.Account.equalsImpl(obj, activeResult)) {
                    execStep793(instance, "Этот аккаунт уже выбран");
                    return true;
                }

                if (((AccountManager)instance).state24 != null) {
                    Object nameResult = AccountManager.Account.nameImpl(((AccountManager)instance).state24);
                    String str = ("Подождите, идёт вход в " + nameResult);
                    execStep460(instance, str);
                    return false;
                }

                execStep90(instance, minecraft);
                boolean launcherResult = AccountManager.Account.launcherImpl(obj);
                Object obj3;
                if (launcherResult) {
                    obj3 = null;
                } else {
                    obj3 = AccountManager.Account.resolveObject249(obj);
                }

                ((AccountManager)instance).state25 = obj3;
                List list = ((AccountManager)instance).entries4;
                evalCheck73(instance, list);
                if (AccountManager.Account.microsoftImpl(obj)) {
                    execStep439(instance, minecraft, obj);
                    return true;
                }

                if (AccountManager.Account.launcherImpl(obj)) {
                    execStep39(instance, minecraft);
                } else {
                    ClientRuntimeAdapters.execStep597(instance, minecraft, obj);
                }

                Object nameResult2 = AccountManager.Account.nameImpl(obj);
                String str2 = ("Выбран аккаунт: " + nameResult2);
                execStep793(instance, str2);
                return true;
            } else {
                execStep460(instance, "Для смены аккаунта вернитесь в главное меню");
                return false;
            }
        } else {
            return false;
        }
    }

    public static Object activeImpl(Object instance) {
        execStep319(instance);
        Minecraft minecraft = Minecraft.getInstance();
        User user;
        if (minecraft == null) {
            user = null;
        } else {
            user = minecraft.getUser();
        }

        if (user == null) {
            return null;
        }

        Object obj = ((AccountManager)instance).state22;
        if (user == obj) {
            return ((AccountManager)instance).state21;
        }

        for (Object obj2 : ((AccountManager)instance).entries4) {
            AccountManager.Account obj3 = (AccountManager.Account)obj2;
            Object obj4 = AccountManager.Account.resolveObject249(obj3);
            UUID profileId = user.getProfileId();
            if (((UUID)obj4).equals(profileId)) {
                Object nameResult = AccountManager.Account.nameImpl(obj3);
                String name = user.getName();
                if (((String)nameResult).equals(name)) {
                    return obj3;
                }
            }
        }

        return ((AccountManager)instance).state21;
    }

    public static Object addImpl(Object instance, Object obj) {
        String obj2;
        if (obj == null) {
            obj2 = "";
        } else {
            obj2 = ((String)obj).strip();
        }

        if (!runStep149(obj2)) {
            execStep460(instance, "Ник: 1–16 латинских букв, цифр или _");
            return null;
        }

        for (Object obj3 : (List)accountsImpl(instance)) {
            AccountManager.Account obj4 = (AccountManager.Account)obj3;
            if (!AccountManager.Account.microsoftImpl(obj4) && ((String)AccountManager.Account.nameImpl(obj4)).equalsIgnoreCase(obj2)) {
                execStep793(instance, "Этот аккаунт уже сохранён");
                return obj4;
            }
        }

        if (((AccountManager)instance).entries4.size() >= 64) {
            execStep460(instance, "Можно сохранить до 64 аккаунтов");
            return null;
        }

        Object obj5 = resolveObject131(obj2);
        AccountManager.Account account = new AccountManager.Account((UUID)obj5, obj2, false, false);
        List list = ((AccountManager)instance).entries4;
        ArrayList list2 = new ArrayList(list);
        list2.add(account);
        if (!evalCheck73(instance, list2)) {
            return null;
        }

        List obj6 = List.copyOf(list2);
        ((AccountManager)instance).entries4 = obj6;
        rebuildAccountsImpl(instance);
        execStep793(instance, "Аккаунт сохранён");
        return account;
    }

    public static Object addMicrosoftImpl(Object instance, Object obj) {
        Object obj2 = obj;
        Object obj3 = MicrosoftAuthentication.Profile.idImpl(obj);
        Object nameResult = MicrosoftAuthentication.Profile.nameImpl(obj);
        AccountManager.Account account = new AccountManager.Account((UUID)obj3, (String)nameResult, false, true);
        int i = ((AccountManager)instance).entries4.size() + 1;
        ArrayList list = new ArrayList(i);
        boolean flag = false;

        for (Object obj4 : ((AccountManager)instance).entries4) {
            AccountManager.Account obj5 = (AccountManager.Account)obj4;
            if (AccountManager.Account.microsoftImpl(obj5)) {
                Object obj6 = AccountManager.Account.resolveObject249(obj5);
                Object obj7 = MicrosoftAuthentication.Profile.idImpl(obj2);
                if (((UUID)obj6).equals(obj7)) {
                    list.add(account);
                    flag = true;
                    continue;
                }
            }

            list.add(obj5);
        }

        if (!flag) {
            if (((AccountManager)instance).entries4.size() >= 64) {
                execStep460(instance, "Можно сохранить до 64 аккаунтов");
                return null;
            }

            list.add(account);
        }

        Map obj8 = ((AccountManager)instance).table4;
        Object obj9 = AccountManager.Account.resolveObject249(account);
        Object secretResult = MicrosoftAuthentication.Profile.secretImpl(obj2);
        obj8.put(obj9, secretResult);
        if (!evalCheck73(instance, list)) {
            return null;
        }

        List obj10 = List.copyOf(list);
        ((AccountManager)instance).entries4 = obj10;
        rebuildAccountsImpl(instance);
        return account;
    }

    public static Object clientIdImpl(Object instance) {
        return ((AccountManager)instance).label10;
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;
        Path path = ((AccountManager)instance).path1;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile(path, linkOptionArr)) {
            try {
                if (Long.compare(Files.size(((AccountManager)obj).path1), 262144L) > 0) {
                    throw Exceptions.rethrow(new IOException("Oversized profile store"));
                }

                Path obj2 = ((AccountManager)obj).path1;
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(Files.readString(obj2, utf8)).getAsJsonObject();
                if (asJsonObject.has("microsoftClientId") && asJsonObject.get("microsoftClientId").isJsonPrimitive()) {
                    String asString = asJsonObject.get("microsoftClientId").getAsString();
                    ((AccountManager)obj).label10 = asString;
                }

                JsonArray asJsonArray = asJsonObject.getAsJsonArray("accounts");
                ArrayList list = new ArrayList();
                HashSet set = new HashSet();
                HashSet set2 = new HashSet();

                for (Object obj3 : asJsonArray) {
                    JsonObject asJsonObject2 = ((JsonElement)obj3).getAsJsonObject();
                    String asString2 = asJsonObject2.get("name").getAsString();
                    boolean flag = evalCheck196(asJsonObject2, "microsoft");
                    boolean flag2 = flag;
                    if (runStep149(asString2) && list.size() < 64) {
                        Object obj4;
                        if (flag2) {
                            obj4 = UUID.fromString(asJsonObject2.get("id").getAsString());
                            Stream stream2 = list.stream();
                            Predicate pred = resolvePredicate93((UUID)obj4);
                            if (stream2.anyMatch(pred)) {
                                continue;
                            }

                            Object obj5 = resolveObject232(asJsonObject2);
                            if (obj5 != null) {
                                ((AccountManager)obj).table4.put(obj4, obj5);
                            }
                        } else {
                            Locale root = Locale.ROOT;
                            String str = asString2.toLowerCase(root);
                            if (!set2.add(str)) {
                                continue;
                            }

                            obj4 = resolveObject131(asString2);
                        }

                        AccountManager.Account account = new AccountManager.Account((UUID)obj4, asString2, false, flag);
                        list.add(account);
                        if (evalCheck196(asJsonObject2, "favorite")) {
                            set.add(obj4);
                        }
                    }
                }

                List obj6 = List.copyOf(list);
                ((AccountManager)obj).entries4 = obj6;
                Set set3 = Set.copyOf(set);
                ((AccountManager)obj).tracked4 = set3;
                if (asJsonObject.has("lastActive")) {
                    try {
                        UUID obj7 = UUID.fromString(asJsonObject.get("lastActive").getAsString());
                        ((AccountManager)obj).state25 = obj7;
                    } catch (RuntimeException runtimeException) {
                    }
                }
            } catch (Throwable failure2) {
                if (!(failure2 instanceof RuntimeException) && !(failure2 instanceof IOException)) {
                    throw Exceptions.rethrow(failure2);
                }

                Exception obj8 = (Exception)failure2;
                execStep460(obj, "Не удалось прочитать сохранённые аккаунты");
            }
        }

    }

    public static boolean removeImpl(Object instance, Object obj) {
        if (obj == null) {
            return false;
        }

        if (AccountManager.Account.launcherImpl(obj)) {
            return false;
        }

        if (!((AccountManager)instance).entries4.contains(obj)) {
            return false;
        }

        Object activeResult = activeImpl(instance);
        if (AccountManager.Account.equalsImpl(obj, activeResult)) {
            Object obj2 = ((AccountManager)instance).state21;
            if (!activateImpl(instance, obj2)) {
                return false;
            }
        }

        List obj3 = ((AccountManager)instance).entries4;
        ArrayList list = new ArrayList(obj3);
        list.remove(obj);
        Set set = ((AccountManager)instance).tracked4;
        HashSet set2 = new HashSet(set);
        Object obj4 = AccountManager.Account.resolveObject249(obj);
        set2.remove(obj4);
        Map map = ((AccountManager)instance).table4;
        Object obj5 = AccountManager.Account.resolveObject249(obj);
        Object obj6 = map.remove(obj5);
        MicrosoftAuthentication.Secret secret = (MicrosoftAuthentication.Secret)obj6;
        if (!runStep150(instance, list, set2)) {
            if (secret != null) {
                Map obj7 = ((AccountManager)instance).table4;
                Object obj8 = AccountManager.Account.resolveObject249(obj);
                obj7.put(obj8, secret);
            }

            return false;
        } else {
            Set obj9 = Set.copyOf(set2);
            ((AccountManager)instance).tracked4 = obj9;
            List list2 = List.copyOf(list);
            ((AccountManager)instance).entries4 = list2;
            rebuildAccountsImpl(instance);
            execStep793(instance, "Аккаунт удалён");
            return true;
        }
    }

    public static Object statusImpl(Object instance) {
        return ((AccountManager)instance).label11;
    }

    public static boolean runStep31(Object obj, Object obj2) {
        if (obj2 == null) {
            return false;
        }

        if (AccountManager.Account.launcherImpl(obj2)) {
            return false;
        }

        if (!((AccountManager)obj).entries4.contains(obj2)) {
            return false;
        }

        Set obj3 = ((AccountManager)obj).tracked4;
        Object obj4 = AccountManager.Account.resolveObject249(obj2);
        return obj3.contains(obj4);
    }

    public static Object resolveObject131(Object obj) {
        String obj2 = ("OfflinePlayer:" + obj);
        Charset utf8 = StandardCharsets.UTF_8;
        return UUID.nameUUIDFromBytes(obj2.getBytes(utf8));
    }

    public static Object resolveObject319(Object obj) {
        return ((AccountManager)obj).state24;
    }

    public static void rebuildAccountsImpl(Object instance) {
        List obj = ((AccountManager)instance).entries4;
        ArrayList list = new ArrayList(obj);
        Comparator comparator = Comparator.comparing(resolveFunction89((AccountManager)instance));
        list.sort(comparator);
        List list2 = List.copyOf(list);
        ((AccountManager)instance).entries5 = list2;
    }

    public static void execStep269(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        MinecraftAccessor minecraftAccessor = (MinecraftAccessor)minecraft;
        Object userResult = AccountManager.SessionSnapshot.userImpl(obj2);
        minecraftAccessor.veylance$setUser((User)userResult);
        Object profileResult = AccountManager.SessionSnapshot.profileImpl(obj2);
        minecraftAccessor.veylance$setProfileFuture((CompletableFuture<ProfileResult>)profileResult);
        Object apiResult = AccountManager.SessionSnapshot.apiImpl(obj2);
        minecraftAccessor.veylance$setUserApiService((UserApiService)apiResult);
        Object propertiesResult = AccountManager.SessionSnapshot.propertiesImpl(obj2);
        minecraftAccessor.veylance$setUserPropertiesFuture((CompletableFuture<UserProperties>)propertiesResult);
        Object keysResult = AccountManager.SessionSnapshot.keysImpl(obj2);
        minecraftAccessor.veylance$setProfileKeyPairManager((ProfileKeyPairManager)keysResult);
        Object reportingResult = AccountManager.SessionSnapshot.reportingImpl(obj2);
        minecraftAccessor.veylance$setReportingContext((ReportingContext)reportingResult);
        if (minecraft.getPlayerSocialManager() != null && AccountManager.SessionSnapshot.socialApiImpl(obj2) != null) {
            PlayerSocialManagerAccessor playerSocialManager = (PlayerSocialManagerAccessor)minecraft.getPlayerSocialManager();
            Object socialApiResult = AccountManager.SessionSnapshot.socialApiImpl(obj2);
            playerSocialManager.veylance$setUserApiService((UserApiService)socialApiResult);
        }
    }

    public static Object resolveObject272(Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        MinecraftAccessor minecraftAccessor = (MinecraftAccessor)minecraft;
        User user = minecraft.getUser();
        CompletableFuture completableFuture = minecraftAccessor.veylance$getProfileFuture();
        UserApiService userApiService = minecraftAccessor.veylance$getUserApiService();
        CompletableFuture completableFuture2 = minecraftAccessor.veylance$getUserPropertiesFuture();
        ProfileKeyPairManager profileKeyPairManager = minecraft.getProfileKeyPairManager();
        ReportingContext reportingContext = minecraftAccessor.veylance$getReportingContext();
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        UserApiService userApiService2;
        if (playerSocialManager == null) {
            userApiService2 = null;
        } else {
            userApiService2 = ((PlayerSocialManagerAccessor)minecraft.getPlayerSocialManager()).veylance$getUserApiService();
        }

        return new AccountManager.SessionSnapshot(user, completableFuture, userApiService, completableFuture2, profileKeyPairManager, reportingContext, userApiService2);
    }

    public static long runStep334(Object obj) {
        return ((AccountManager)obj).stamp4;
    }

    public static boolean runStep211(Object obj) {
        return ((AccountManager)obj).enabled15;
    }

    public static boolean runStep171(Object obj, Object obj2) {
        if (obj2 == null) {
            return false;
        }

        if (AccountManager.Account.launcherImpl(obj2)) {
            return false;
        }

        if (!((AccountManager)obj).entries4.contains(obj2)) {
            return false;
        }

        Set obj3 = ((AccountManager)obj).tracked4;
        HashSet set = new HashSet(obj3);
        Object obj4 = AccountManager.Account.resolveObject249(obj2);
        boolean flag = set.add(obj4);
        if (!flag) {
            Object obj5 = AccountManager.Account.resolveObject249(obj2);
            set.remove(obj5);
        }

        List obj6 = ((AccountManager)obj).entries4;
        if (!runStep150(obj, obj6, set)) {
            return false;
        }

        Set obj7 = Set.copyOf(set);
        ((AccountManager)obj).tracked4 = obj7;
        rebuildAccountsImpl(obj);
        String str;
        if (flag) {
            str = "Аккаунт добавлен в избранное";
        } else {
            str = "Аккаунт убран из избранного";
        }

        execStep793(obj, str);
        return true;
    }

    public static void execStep833(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj3 = resolveObject131(obj2);
        AccountManager.Account account = new AccountManager.Account((UUID)obj3, (String)obj2, false, false);
        ClientRuntimeAdapters.execStep597(obj, minecraft, account);
    }

    public static boolean runStep149(Object obj) {
        Object obj2 = obj;
        if (obj != null && !((String)obj).isEmpty() && ((String)obj).length() <= 16) {
            int obj3 = 0;

            while (true) {
                int obj4 = ((String)obj2).length();
                if (obj3 >= obj4) {
                    return true;
                }

                char obj5 = ((String)obj2).charAt(obj3);
                if ((obj5 < 'a' || obj5 > 'z') && (obj5 < 'A' || obj5 > 'Z') && (obj5 < '0' || obj5 > '9') && obj5 != '_') {
                    return false;
                }

                obj3++;
            }
        } else {
            return false;
        }
    }

    public static void execStep39(Object obj, Object obj2) {
        MinecraftAccessor obj3 = (MinecraftAccessor)obj2;
        Object userResult = AccountManager.LauncherSession.userImpl(((AccountManager)obj).state23);
        obj3.veylance$setUser((User)userResult);
        Object profileResult = AccountManager.LauncherSession.profileImpl(((AccountManager)obj).state23);
        obj3.veylance$setProfileFuture((CompletableFuture<ProfileResult>)profileResult);
        Object apiResult = AccountManager.LauncherSession.apiImpl(((AccountManager)obj).state23);
        obj3.veylance$setUserApiService((UserApiService)apiResult);
        Object propertiesResult = AccountManager.LauncherSession.propertiesImpl(((AccountManager)obj).state23);
        obj3.veylance$setUserPropertiesFuture((CompletableFuture<UserProperties>)propertiesResult);
        Object keysResult = AccountManager.LauncherSession.keysImpl(((AccountManager)obj).state23);
        obj3.veylance$setProfileKeyPairManager((ProfileKeyPairManager)keysResult);
        Object reportingResult = AccountManager.LauncherSession.reportingImpl(((AccountManager)obj).state23);
        obj3.veylance$setReportingContext((ReportingContext)reportingResult);
        if (((Minecraft)obj2).getPlayerSocialManager() != null) {
            PlayerSocialManagerAccessor playerSocialManager = (PlayerSocialManagerAccessor)((Minecraft)obj2).getPlayerSocialManager();
            Object socialApiResult = AccountManager.LauncherSession.socialApiImpl(((AccountManager)obj).state23);
            playerSocialManager.veylance$setUserApiService((UserApiService)socialApiResult);
            PlayerSocialManager playerSocialManager2 = ((Minecraft)obj2).getPlayerSocialManager();
            boolean friendsEnabledResult = AccountManager.LauncherSession.friendsEnabledImpl(((AccountManager)obj).state23);
            playerSocialManager2.setFriendListEnabled(friendsEnabledResult);
            PlayerSocialManager playerSocialManager3 = ((Minecraft)obj2).getPlayerSocialManager();
            boolean friendRequestsEnabledResult = AccountManager.LauncherSession.friendRequestsEnabledImpl(((AccountManager)obj).state23);
            playerSocialManager3.setAllowFriendRequests(friendRequestsEnabledResult);
        }
    }

    public static void execStep90(Object obj, Object obj2) {
        if (((AccountManager)obj).state23 == null) {
            MinecraftAccessor obj3 = (MinecraftAccessor)obj2;
            Object obj4 = ((AccountManager)obj).state22;
            CompletableFuture completableFuture = obj3.veylance$getProfileFuture();
            UserApiService userApiService = obj3.veylance$getUserApiService();
            CompletableFuture completableFuture2 = obj3.veylance$getUserPropertiesFuture();
            ProfileKeyPairManager profileKeyPairManager = ((Minecraft)obj2).getProfileKeyPairManager();
            ReportingContext reportingContext = obj3.veylance$getReportingContext();
            boolean flag;
            if (((Minecraft)obj2).getPlayerSocialManager() != null && ((Minecraft)obj2).getPlayerSocialManager().isFriendListEnabled()) {
                flag = true;
            } else {
                flag = false;
            }

            boolean obj5;
            if (((Minecraft)obj2).getPlayerSocialManager() != null && ((Minecraft)obj2).getPlayerSocialManager().isAllowFriendRequests()) {
                obj5 = true;
            } else {
                obj5 = false;
            }

            PlayerSocialManager playerSocialManager = ((Minecraft)obj2).getPlayerSocialManager();
            UserApiService userApiService2;
            if (playerSocialManager == null) {
                userApiService2 = null;
            } else {
                userApiService2 = ((PlayerSocialManagerAccessor)((Minecraft)obj2).getPlayerSocialManager()).veylance$getUserApiService();
            }

            AccountManager.LauncherSession launcherSession = new AccountManager.LauncherSession(
                (User)obj4, completableFuture, userApiService, completableFuture2, profileKeyPairManager, reportingContext, flag, obj5, userApiService2
            );
            ((AccountManager)obj).state23 = launcherSession;
        }
    }

    public static boolean evalCheck73(Object obj, Object obj2) {
        Set obj3 = ((AccountManager)obj).tracked4;
        return runStep150(obj, obj2, obj3);
    }

    public static Object resolveObject232(Object obj) {
        Object obj2 = obj;
        if (((JsonObject)obj).has("sealed") && Platform.isWindows()) {
            try {
                Decoder decoder = Base64.getDecoder();
                String asString = ((JsonObject)obj2).get("sealed").getAsString();
                byte[] bytes = Crypt32Util.cryptUnprotectData(decoder.decode(asString));
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(buildText35(bytes, utf8)).getAsJsonObject();
                String asString2 = asJsonObject.get("refresh").getAsString();
                String asString3 = asJsonObject.get("minecraft").getAsString();
                long asLong = asJsonObject.get("expires").getAsLong();
                return new MicrosoftAuthentication.Secret(asString2, asString3, asLong);
            } catch (LinkageError | RuntimeException failure) {
                return null;
            }
        } else {
            return null;
        }

    }

    public static void execStep319(Object obj) {
        if (((AccountManager)obj).state21 == null) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.getUser() != null) {
                User user = minecraft.getUser();
                ((AccountManager)obj).state22 = user;
                UUID profileId = ((User)((AccountManager)obj).state22).getProfileId();
                String name = ((User)((AccountManager)obj).state22).getName();
                AccountManager.Account account = new AccountManager.Account(profileId, name, true, false);
                ((AccountManager)obj).state21 = account;
                rebuildAccountsImpl(obj);
                return;
            }
        }
    }

    public static void execStep359(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        MinecraftAccessor obj6 = (MinecraftAccessor)obj2;
        Object nameResult = AccountManager.Account.nameImpl(obj3);
        Object obj7 = AccountManager.Account.resolveObject249(obj3);
        Object accessTokenResult = MicrosoftAuthentication.Secret.accessTokenImpl(obj4);
        Optional opt = Optional.empty();
        Optional opt2 = Optional.of(((AccountManager)obj).label10);
        User user = new User((String)nameResult, (UUID)obj7, (String)accessTokenResult, opt, opt2);
        obj6.veylance$setUser(user);
        Supplier supplier = resolveSupplier76((Minecraft)obj2, (AccountManager.Account)obj3);
        TracingExecutor tracingExecutor = Util.nonCriticalIoPool();
        CompletableFuture completableFuture = CompletableFuture.supplyAsync(supplier, tracingExecutor);
        obj6.veylance$setProfileFuture(completableFuture);
        obj6.veylance$setUserApiService((UserApiService)obj5);
        Supplier supplier2 = resolveSupplier19((UserApiService)obj5);
        TracingExecutor tracingExecutor2 = Util.nonCriticalIoPool();
        CompletableFuture completableFuture2 = CompletableFuture.supplyAsync(supplier2, tracingExecutor2);
        obj6.veylance$setUserPropertiesFuture(completableFuture2);
        Path path = ((Minecraft)obj2).gameDirectory.toPath();
        ProfileKeyPairManager profileKeyPairManager = ProfileKeyPairManager.create((UserApiService)obj5, user, path);
        obj6.veylance$setProfileKeyPairManager(profileKeyPairManager);
        ReportingContext reportingContext = ReportingContext.create(ReportEnvironment.local(), (UserApiService)obj5);
        obj6.veylance$setReportingContext(reportingContext);
        if (((Minecraft)obj2).getPlayerSocialManager() != null) {
            ((PlayerSocialManagerAccessor)((Minecraft)obj2).getPlayerSocialManager()).veylance$setUserApiService((UserApiService)obj5);
            ((Minecraft)obj2).getPlayerSocialManager().setFriendListEnabled(false);
            ((Minecraft)obj2).getPlayerSocialManager().setAllowFriendRequests(false);
        }
    }

    public static boolean runStep150(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        JsonObject jsonObject = new JsonObject();
        Integer i = 3;
        jsonObject.addProperty("version", i);
        if (!((AccountManager)obj).label10.equals("00000000402b5328")) {
            String obj6 = ((AccountManager)obj).label10;
            jsonObject.addProperty("microsoftClientId", obj6);
        }

        if (((AccountManager)obj).state25 != null) {
            String obj7 = ((UUID)((AccountManager)obj).state25).toString();
            jsonObject.addProperty("lastActive", obj7);
        }

        JsonArray jsonArray = new JsonArray();

        for (Object obj8 : (List)obj2) {
            AccountManager.Account obj9 = (AccountManager.Account)obj8;
            JsonObject jsonObject2 = new JsonObject();
            Object nameResult = AccountManager.Account.nameImpl(obj9);
            jsonObject2.addProperty("name", (String)nameResult);
            String str = ((UUID)AccountManager.Account.resolveObject249(obj9)).toString();
            jsonObject2.addProperty("id", str);
            Object obj10 = AccountManager.Account.resolveObject249(obj9);
            Boolean flag = ((Set)obj5).contains(obj10);
            jsonObject2.addProperty("favorite", flag);
            if (AccountManager.Account.microsoftImpl(obj9)) {
                Boolean obj11 = true;
                jsonObject2.addProperty("microsoft", obj11);
                Map map = ((AccountManager)obj4).table4;
                Object obj12 = AccountManager.Account.resolveObject249(obj9);
                Object obj13 = map.get(obj12);
                Object obj14 = resolveObject288((MicrosoftAuthentication.Secret)obj13);
                if (obj14 != null) {
                    jsonObject2.addProperty("sealed", (String)obj14);
                }
            }

            jsonArray.add(jsonObject2);
        }

        jsonObject.add("accounts", jsonArray);
        Path path = ((AccountManager)obj4).path1;
        String str2 = ((String.valueOf(((AccountManager)obj4).path1.getFileName())) + ".tmp");
        Path path2 = path.resolveSibling(str2);

        boolean flag2;
        label117: {
            boolean obj17;
            try {
                try {
                    Path parent = ((AccountManager)obj4).path1.getParent();
                    FileAttribute[] fileAttributeArr = new FileAttribute[0];
                    Files.createDirectories(parent, fileAttributeArr);
                    String str3 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
                    Charset utf8 = StandardCharsets.UTF_8;
                    OpenOption[] openOptionArr = new OpenOption[0];
                    Files.writeString(path2, str3, utf8, openOptionArr);

                    try {
                        Path obj15 = ((AccountManager)obj4).path1;
                        CopyOption[] copyOptionArr = new CopyOption[2];
                        StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                        copyOptionArr[0] = replaceExisting;
                        StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                        copyOptionArr[1] = atomicMove;
                        Files.move(path2, obj15, copyOptionArr);
                    } catch (Throwable failure) {
                        if (!(failure instanceof AtomicMoveNotSupportedException atomicMoveNotSupportedException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        Path obj16 = ((AccountManager)obj4).path1;
                        CopyOption[] copyOptionArr2 = new CopyOption[1];
                        StandardCopyOption replaceExisting2 = StandardCopyOption.REPLACE_EXISTING;
                        copyOptionArr2[0] = replaceExisting2;
                        Files.move(path2, obj16, copyOptionArr2);
                    }

                    flag2 = true;
                    break label117;
                } catch (Throwable failure2) {
                    if (!(failure2 instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure2);
                    }

                    execStep460(obj4, "Не удалось сохранить аккаунты");
                    obj17 = false;
                }
            } catch (Throwable failure3) {
                try {
                    Files.deleteIfExists(path2);
                } catch (Throwable failure4) {
                    if (!(failure4 instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure4);
                    }
                }

                throw Exceptions.rethrow(failure3);
            }

            try {
                Files.deleteIfExists(path2);
            } catch (Throwable failure5) {
                if (!(failure5 instanceof IOException ioEx4)) {
                    throw Exceptions.rethrow(failure5);
                }
            }

            return obj17;
        }

        try {
            Files.deleteIfExists(path2);
        } catch (Throwable failure6) {
            if (!(failure6 instanceof IOException ioEx3)) {
                throw Exceptions.rethrow(failure6);
            }
        }

        return flag2;


    }

    public static void execStep439(Object obj, Object obj2, Object obj3) {
        Map obj4 = ((AccountManager)obj).table4;
        Object obj5 = AccountManager.Account.resolveObject249(obj3);
        Object obj6 = obj4.get(obj5);
        MicrosoftAuthentication.Secret secret = (MicrosoftAuthentication.Secret)obj6;
        if (secret == null) {
            Object nameResult = AccountManager.Account.nameImpl(obj3);
            String str = ("Войдите в " + nameResult + " через Microsoft заново");
            execStep460(obj, str);
        } else {
            ((AccountManager)obj).state24 = obj3;
            Object nameResult2 = AccountManager.Account.nameImpl(obj3);
            String str2 = ("Вход в " + nameResult2 + "…");
            execStep793(obj, str2);
            Runnable task = resolveRunnable231((AccountManager)obj, secret, (Minecraft)obj2, (AccountManager.Account)obj3);
            TracingExecutor tracingExecutor = Util.nonCriticalIoPool();
            CompletableFuture.runAsync(task, tracingExecutor);
        }
    }

    public static boolean evalCheck196(Object obj, Object obj2) {
        return ((JsonObject)obj).has((String)obj2)
            && ((JsonObject)obj).get((String)obj2).isJsonPrimitive()
            && ((JsonObject)obj).get((String)obj2).getAsJsonPrimitive().isBoolean()
            && ((JsonObject)obj).get((String)obj2).getAsBoolean();
    }

    public static void execStep460(Object obj, Object obj2) {
        execStep793(obj, obj2);
        ((AccountManager)obj).enabled15 = true;
    }

    public static void execStep793(Object obj, Object obj2) {
        ((AccountManager)obj).label11 = (String)obj2;
        ((AccountManager)obj).enabled15 = false;
        long l = System.nanoTime();
        ((AccountManager)obj).stamp4 = l;
    }

    public static Object resolveObject288(Object obj) {
        if (obj != null && Platform.isWindows()) {
            JsonObject jsonObject = new JsonObject();
            Object refreshTokenResult = MicrosoftAuthentication.Secret.refreshTokenImpl(obj);
            jsonObject.addProperty("refresh", (String)refreshTokenResult);
            Object accessTokenResult = MicrosoftAuthentication.Secret.accessTokenImpl(obj);
            jsonObject.addProperty("minecraft", (String)accessTokenResult);
            Long expiresAtResult = MicrosoftAuthentication.Secret.expiresAtImpl(obj);
            jsonObject.addProperty("expires", expiresAtResult);

            try {
                Encoder encoder = Base64.getEncoder();
                String str = jsonObject.toString();
                Charset utf8 = StandardCharsets.UTF_8;
                byte[] bytes = Crypt32Util.cryptProtectData(str.getBytes(utf8));
                return encoder.encodeToString(bytes);
            } catch (LinkageError | RuntimeException failure) {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Runnable makeReturn588(AccountManager accountManager, MicrosoftAuthentication.Secret secret, Minecraft mc, AccountManager.Account account) {
        return () -> { AccountManager.writeValue670(accountManager, secret, mc, account); };
    }

    public static Supplier<ProfileResult> makeReturn595(Minecraft mc, AccountManager.Account account) {
        return () -> AccountManager.readValue1033(mc, account);
    }

    public static Supplier<UserProperties> makeReturn602(UserApiService userApiService) {
        return () -> AccountManager.readValue1034(userApiService);
    }

    public static Function<AccountManager.Account, Boolean> makeReturn610(AccountManager accountManager) {
        return (_p0) -> AccountManager.readValue1035(accountManager, (AccountManager.Account)_p0);
    }

    public static Predicate<AccountManager.Account> makeReturn616(UUID uuid) {
        return (_p0) -> AccountManager.readValue1036(uuid, (AccountManager.Account)_p0);
    }

    public static Runnable makeReturn618(
        AccountManager accountManager,
        AccountManager.Account account,
        MicrosoftAuthentication.Secret secret,
        MicrosoftAuthentication.Secret secret2,
        Minecraft mc,
        UserApiService userApiService
    ) {
        return () -> { AccountManager.writeValue671(accountManager, account, secret, secret2, mc, userApiService); };
    }

    public static Runnable makeReturn619(AccountManager accountManager, MicrosoftAuthentication.AuthException authException) {
        return () -> { AccountManager.writeValue672(accountManager, authException); };
    }

    public static Runnable makeReturn620(AccountManager accountManager, AccountManager.Account account) {
        return () -> { AccountManager.writeValue673(accountManager, account); };
    }

    public static void writeValue670(AccountManager accountManager, MicrosoftAuthentication.Secret secret, Minecraft mc, AccountManager.Account account) {
        accountManager.lmb_signIn_0(secret, mc, account);
    }

    public static ProfileResult readValue1033(Minecraft mc, AccountManager.Account account) {
        return lmb_applyMicrosoft_0(mc, account);
    }

    public static UserProperties readValue1034(UserApiService userApiService) {
        return lmb_applyMicrosoft_1(userApiService);
    }

    public static Boolean readValue1035(AccountManager accountManager, AccountManager.Account account) {
        return accountManager.lmb_rebuildAccounts_0(account);
    }

    public static boolean readValue1036(UUID uuid, AccountManager.Account account) {
        return lmb_load_0(uuid, account);
    }

    public static void writeValue671(
        AccountManager accountManager,
        AccountManager.Account account,
        MicrosoftAuthentication.Secret secret,
        MicrosoftAuthentication.Secret secret2,
        Minecraft mc,
        UserApiService userApiService
    ) {
        accountManager.lmb_signIn_1(account, secret, secret2, mc, userApiService);
    }

    public static void writeValue672(AccountManager accountManager, MicrosoftAuthentication.AuthException authException) {
        accountManager.lmb_signIn_2(authException);
    }

    public static void writeValue673(AccountManager accountManager, AccountManager.Account account) {
        accountManager.lmb_signIn_3(account);
    }

    static {
        String[] obj = new String[0];
        Path path = ClientPaths.resolvePath("veylance-accounts.json", obj);
        AccountManager instance = new AccountManager(path);
        INSTANCE = instance;
    }

    public record Account(UUID id, String name, boolean launcher, boolean microsoft) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public UUID id() {
            return (UUID)resolveObject249(this);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public boolean launcher() {
            return launcherImpl(this);
        }

        public boolean microsoft() {
            return microsoftImpl(this);
        }

        private static String buildText31(AccountManager.Account account) {
            return RecordSupport.toString(account, AccountManager.Account.class, "id;name;launcher;microsoft", "1:id\n1:name\n1:launcher\n1:microsoft");
        }

        private static int calcNum200(AccountManager.Account account) {
            return RecordSupport.hashCode(account, AccountManager.Account.class, "id;name;launcher;microsoft", "1:id\n1:name\n1:launcher\n1:microsoft");
        }

        private static boolean evalCheck498(AccountManager.Account account, Object obj) {
            return RecordSupport.equals(account, obj, AccountManager.Account.class, "id;name;launcher;microsoft", "1:id\n1:name\n1:launcher\n1:microsoft");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck498((AccountManager.Account)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum200((AccountManager.Account)instance);
        }

        public static Object resolveObject249(Object obj) {
            return ((AccountManager.Account)obj).id;
        }

        public static boolean launcherImpl(Object instance) {
            return ((AccountManager.Account)instance).launcher;
        }

        public static boolean microsoftImpl(Object instance) {
            return ((AccountManager.Account)instance).microsoft;
        }

        public static Object nameImpl(Object instance) {
            return ((AccountManager.Account)instance).name;
        }

        public static Object toStringImpl(Object instance) {
            return buildText31((AccountManager.Account)instance);
        }
    }

    public record LauncherSession(
        User user,
        CompletableFuture<ProfileResult> profile,
        UserApiService api,
        CompletableFuture<UserProperties> properties,
        ProfileKeyPairManager keys,
        ReportingContext reporting,
        boolean friendsEnabled,
        boolean friendRequestsEnabled,
        UserApiService socialApi
    ) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public User user() {
            return (User)userImpl(this);
        }

        public CompletableFuture<ProfileResult> profile() {
            return (CompletableFuture<ProfileResult>)profileImpl(this);
        }

        public UserApiService api() {
            return (UserApiService)apiImpl(this);
        }

        public CompletableFuture<UserProperties> properties() {
            return (CompletableFuture<UserProperties>)propertiesImpl(this);
        }

        public ProfileKeyPairManager keys() {
            return (ProfileKeyPairManager)keysImpl(this);
        }

        public ReportingContext reporting() {
            return (ReportingContext)reportingImpl(this);
        }

        public boolean friendsEnabled() {
            return friendsEnabledImpl(this);
        }

        public boolean friendRequestsEnabled() {
            return friendRequestsEnabledImpl(this);
        }

        public UserApiService socialApi() {
            return (UserApiService)socialApiImpl(this);
        }

        private static String buildText4(AccountManager.LauncherSession launcherSession) {
            return RecordSupport.toString(
                launcherSession,
                AccountManager.LauncherSession.class,
                "user;profile;api;properties;keys;reporting;friendsEnabled;friendRequestsEnabled;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:friendsEnabled\n1:friendRequestsEnabled\n1:socialApi"
            );
        }

        private static int calcNum187(AccountManager.LauncherSession launcherSession) {
            return RecordSupport.hashCode(
                launcherSession,
                AccountManager.LauncherSession.class,
                "user;profile;api;properties;keys;reporting;friendsEnabled;friendRequestsEnabled;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:friendsEnabled\n1:friendRequestsEnabled\n1:socialApi"
            );
        }

        private static boolean evalCheck542(AccountManager.LauncherSession launcherSession, Object obj) {
            return RecordSupport.equals(
                launcherSession,
                obj,
                AccountManager.LauncherSession.class,
                "user;profile;api;properties;keys;reporting;friendsEnabled;friendRequestsEnabled;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:friendsEnabled\n1:friendRequestsEnabled\n1:socialApi"
            );
        }

        public static Object apiImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).api;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck542((AccountManager.LauncherSession)instance, obj);
        }

        public static boolean friendRequestsEnabledImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).friendRequestsEnabled;
        }

        public static boolean friendsEnabledImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).friendsEnabled;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum187((AccountManager.LauncherSession)instance);
        }

        public static Object keysImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).keys;
        }

        public static Object profileImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).profile;
        }

        public static Object propertiesImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).properties;
        }

        public static Object reportingImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).reporting;
        }

        public static Object socialApiImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).socialApi;
        }

        public static Object toStringImpl(Object instance) {
            return buildText4((AccountManager.LauncherSession)instance);
        }

        public static Object userImpl(Object instance) {
            return ((AccountManager.LauncherSession)instance).user;
        }
    }

    public record SessionSnapshot(
        User user,
        CompletableFuture<ProfileResult> profile,
        UserApiService api,
        CompletableFuture<UserProperties> properties,
        ProfileKeyPairManager keys,
        ReportingContext reporting,
        UserApiService socialApi
    ) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public User user() {
            return (User)userImpl(this);
        }

        public CompletableFuture<ProfileResult> profile() {
            return (CompletableFuture<ProfileResult>)profileImpl(this);
        }

        public UserApiService api() {
            return (UserApiService)apiImpl(this);
        }

        public CompletableFuture<UserProperties> properties() {
            return (CompletableFuture<UserProperties>)propertiesImpl(this);
        }

        public ProfileKeyPairManager keys() {
            return (ProfileKeyPairManager)keysImpl(this);
        }

        public ReportingContext reporting() {
            return (ReportingContext)reportingImpl(this);
        }

        public UserApiService socialApi() {
            return (UserApiService)socialApiImpl(this);
        }

        private static String buildText106(AccountManager.SessionSnapshot sessionSnapshot) {
            return RecordSupport.toString(
                sessionSnapshot,
                AccountManager.SessionSnapshot.class,
                "user;profile;api;properties;keys;reporting;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:socialApi"
            );
        }

        private static int calcNum245(AccountManager.SessionSnapshot sessionSnapshot) {
            return RecordSupport.hashCode(
                sessionSnapshot,
                AccountManager.SessionSnapshot.class,
                "user;profile;api;properties;keys;reporting;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:socialApi"
            );
        }

        private static boolean evalCheck575(AccountManager.SessionSnapshot sessionSnapshot, Object obj) {
            return RecordSupport.equals(
                sessionSnapshot,
                obj,
                AccountManager.SessionSnapshot.class,
                "user;profile;api;properties;keys;reporting;socialApi",
                "1:user\n1:profile\n1:api\n1:properties\n1:keys\n1:reporting\n1:socialApi"
            );
        }

        public static Object apiImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).api;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck575((AccountManager.SessionSnapshot)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum245((AccountManager.SessionSnapshot)instance);
        }

        public static Object keysImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).keys;
        }

        public static Object profileImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).profile;
        }

        public static Object propertiesImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).properties;
        }

        public static Object reportingImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).reporting;
        }

        public static Object socialApiImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).socialApi;
        }

        public static Object toStringImpl(Object instance) {
            return buildText106((AccountManager.SessionSnapshot)instance);
        }

        public static Object userImpl(Object instance) {
            return ((AccountManager.SessionSnapshot)instance).user;
        }
    }
}
