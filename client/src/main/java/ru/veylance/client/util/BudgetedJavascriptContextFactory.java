package ru.veylance.client.util;

import org.mozilla.javascript.ClassShutter;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;

public class BudgetedJavascriptContextFactory extends ContextFactory {
    @Override
    protected boolean hasFeature(Context context_arg, int featureIndex) {
        Object instance = this;
        Object context = context_arg;
        return ((BudgetedJavascriptContextFactory)instance).evalCheck432((Context)context, featureIndex);
        }

    @Override
    protected void observeInstructionCount(Context context_arg, int instructionCount) {
        Object instance = this;
        Object context = context_arg;
        Class<JavascriptRuntime.Budget> obj = JavascriptRuntime.Budget.class;
        JavascriptRuntime.Budget threadLocal = (JavascriptRuntime.Budget)((Context)context).getThreadLocal(obj);
        if (threadLocal != null) {
            int left = threadLocal.left - 1;
            threadLocal.left = left;
            if (left < 0) {
                throw Exceptions.rethrow(new Error("слишком долгий код (бесконечный цикл?)"));
            }
        }

        }

    @Override
    protected Context makeContext() {
        Object instance = this;
        Context context = ((BudgetedJavascriptContextFactory)instance).resolveContext();
        context.setOptimizationLevel(-1);
        context.setInstructionObserverThreshold(10000);
        context.setLanguageVersion(200);
        ClassShutter classShutter = resolveClassShutter();
        context.setClassShutter(classShutter);
        return (Context)(context);
        }

    private static boolean lmb_makeContext_0(String var0_arg) {
        Object obj = var0_arg;
        Object obj2 = JavascriptRuntime.readValue1000();
        return ((String)obj).startsWith((String)obj2)
            || ((String)obj).equals("java.lang.String")
            || ((String)obj).equals("java.lang.Double")
            || ((String)obj).equals("java.lang.Integer")
            || ((String)obj).equals("java.lang.Boolean")
            || ((String)obj).equals("java.lang.Object");
        }

    private static ClassShutter resolveClassShutter() {
        return ((ClassShutter)((_p0) -> BudgetedJavascriptContextFactory.readValue399(_p0)));
    }

    public boolean evalCheck432(Context context, int i) {
        return super.hasFeature(context, i);
    }

    public Context resolveContext() {
        return super.makeContext();
    }

    public static boolean readValue399(String str) {
        return lmb_makeContext_0(str);
    }

}
