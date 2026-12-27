package ru.veylance.client.module.misc;
import ru.veylance.client.module.*;
import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
public final class DoubleJoinerModule extends ClientModule {
 public DoubleJoinerModule(){
  super("doublejoiner","DoubleJoiner",ModuleCategory.SAFE_MODE,"hud-command",0F,false);
  DoubleJoiner.register();
  ChoiceSetting nickname = (ChoiceSetting)addSetting(new ChoiceSetting("guest-name", "Ник второго ПК",
   java.util.List.of("Как у основного", "Сгенерированный"), "Как у основного"));
  nickname.setChangeListener(() -> DoubleJoiner.generatedName("Сгенерированный".equals(nickname.getValue())));
  ChoiceSetting duration = (ChoiceSetting)addSetting(new ChoiceSetting("control-duration", "Срок управления",
   java.util.List.of("До возврата F10", "2 минуты"), "До возврата F10"));
  duration.setChangeListener(() -> DoubleJoiner.controlSeconds("2 минуты".equals(duration.getValue()) ? 120 : 0));
  BooleanSetting inventory = (BooleanSetting)addSetting(new BooleanSetting("inventory-control", "Управление инвентарём", true));
  inventory.setChangeListener(() -> DoubleJoiner.inventoryControl(inventory.getValue()));
  action("vds-open","Подключить второй ПК",DoubleJoiner::startVds);
  action("vds-generate","Сгенерировать новый адрес VDS",DoubleJoiner::regenerateVds);
  action("vds-address","Скопировать VDS_IP:port",DoubleJoiner::copyVdsAddress);
  action("vds-guest","Скопировать ник второго устройства",DoubleJoiner::copyVdsGuestName);
  action("vds-command","Скопировать CMD-команду",DoubleJoiner::copyVdsCommand);
  action("vds-close","Отключить второй ПК",DoubleJoiner::stop);
  action("control","Передать управление второму ПК",DoubleJoiner::armControl);
  action("reclaim","Забрать управление (F10)",DoubleJoiner::reclaim);
  action("unhook-second","Анхук для второго ПК",DoubleJoiner::unhookForSecondPc);
  action("helper-command","Скопировать команду helper",dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::copySetupCommand);
  action("helper-clean","Очистить логи второго ПК",dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::clean);
  action("helper-rewrite","Исправить лог второго ПК",dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::rewriteServerLog);
  action("powershell-fixlog","Скопировать PowerShell FixLog",dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::copyPowerShellFixCommand);
  
  addSetting(new ActionSetting("status","Управление","Текущее состояние подключения","arrow","Статус", () -> DoubleJoiner.controlActive() ? "Управляет второй ПК" : "Управляет основной ПК", DoubleJoiner::reportStatus));
  action("close","Закрыть вход",DoubleJoiner::stop);
 }
 private void action(String id,String title,Runnable run){addSetting(new ActionSetting(id,title,"DoubleJoiner","arrow",run));}
 @Override protected void onEnable(){if(!DoubleJoiner.enabled())DoubleJoiner.toggleEnabled();}
 @Override protected void onDisable(){if(DoubleJoiner.enabled())DoubleJoiner.toggleEnabled();else DoubleJoiner.stop();}
}
