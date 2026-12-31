package com.liu.dailycat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** 系统闹钟到点后在这里发通知：不需要 App 在后台运行 */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent it) {
        if (it == null) return;
        String title = it.getStringExtra("title");
        String body = it.getStringExtra("body");
        int id = it.getIntExtra("nid", it.getIntExtra("rc", 1001));   // 两个备份闹钟共用同一个通知 id
        String key = it.getStringExtra("key");
        long planned = it.getLongExtra("planned", 0);
        long now = System.currentTimeMillis();

        /* 两个闹钟互为备份，同一个提醒只能弹一次。
           去重键 = 提醒标识 + 计划触发时刻：
             · 同一提醒的两个备份闹钟，key 和 planned 都相同，谁先到谁发，
               后到的那次（哪怕被 Doze 拖了十几分钟）会被丢掉
             · 用户改了提醒时间，planned 跟着变，不会被上一次的记录误拦
           窗口给到 12 小时，足以覆盖系统的任何延迟；同一个提醒本来也不会
           在一天内重复触发。 */
        if (key != null) {
            try {
                android.content.SharedPreferences sp =
                        ctx.getSharedPreferences("fired", Context.MODE_PRIVATE);
                String dk = key + "@" + planned;
                long last = sp.getLong(dk, 0);
                if (last > 0 && now - last < 12 * 3600 * 1000L) return;
                android.content.SharedPreferences.Editor ed = sp.edit();
                if (sp.getAll().size() > 300) ed.clear();   // 别让这个文件无限增长
                ed.putLong(dk, now)
                        .putString("lastDiag", planned + "|" + now)
                        .apply();
            } catch (Exception ignored) {
            }
        }
        Notifier.show(ctx, title, body, id);
    }
}
