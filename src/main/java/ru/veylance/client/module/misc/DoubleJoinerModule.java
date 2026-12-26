package ru.veylance.client.module.misc;
import ru.veylance.client.module.*;
import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
public final class DoubleJoinerModule extends ClientModule {
 public DoubleJoinerModule(){
  super("doublejoiner","DoubleJoiner",ModuleCategory.MISC,"hud-command",0F,false);
  DoubleJoiner.register();
  action("open","Открыть вход",DoubleJoiner::openEntry);
  action("address","Скопировать локальный адрес",DoubleJoiner::copyLocalAddress);
  action("control","Передать управление на 2 минуты",DoubleJoiner::armControl);
  action("reclaim","Забрать управление (F10)",DoubleJoiner::reclaim);
  
  action("inventory","Переключить управление инвентарём",DoubleJoiner::toggleBridgeInventory);
  addSetting(new ActionSetting("status","Управление","Текущее состояние подключения","arrow","Статус", () -> DoubleJoiner.controlActive() ? "Управляет второе окно" : "Управляет основное окно", DoubleJoiner::reportStatus));
  action("close","Закрыть вход",DoubleJoiner::stop);
 }
 private void action(String id,String title,Runnable run){addSetting(new ActionSetting(id,title,"DoubleJoiner","arrow",run));}
 @Override protected void onEnable(){if(!DoubleJoiner.enabled())DoubleJoiner.toggleEnabled();}
 @Override protected void onDisable(){if(DoubleJoiner.enabled())DoubleJoiner.toggleEnabled();else DoubleJoiner.stop();}
}
