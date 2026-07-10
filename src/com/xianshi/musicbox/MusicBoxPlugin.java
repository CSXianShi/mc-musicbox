package com.xianshi.musicbox;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.stream.Collectors;

public class MusicBoxPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {
    static class Song {
        final String id;
        final String title;
        final String artist;
        final int duration;
        Song(String id, String title, String artist, int duration) {
            this.id = id; this.title = title; this.artist = artist; this.duration = duration;
        }
        String sound() { return "music:" + id; }
        String display() { return title + " - " + artist; }
    }

    private final List<Song> songs = new ArrayList<>();
    private final Deque<Song> queue = new ArrayDeque<>();
    private Song current = null;
    private BukkitTask nextTask = null;

    @Override public void onEnable() {
        loadSongs();
        Objects.requireNonNull(getCommand("music")).setExecutor(this);
        Objects.requireNonNull(getCommand("music")).setTabCompleter(this);
        getLogger().info("MusicBox enabled with " + songs.size() + " songs.");
    }

    @Override public void onDisable() {
        stopAllSounds();
        if (nextTask != null) nextTask.cancel();
        queue.clear(); current = null;
    }

    private void loadSongs() {
        songs.clear();
        songs.add(new Song("supernatural", "supernatural", "Ariana Grande", 163));
        songs.add(new Song("yes_and", "yes, and?", "Ariana Grande", 215));
        songs.add(new Song("maggots_for_brains", "maggots for brains", "Olivia Rodrigo", 240));
        songs.add(new Song("ss26", "SS26", "Charli xcx", 168));
        songs.add(new Song("everything_romantic_caroline", "Everything is romantic featuring caroline polachek", "Charli xcx & Caroline Polachek", 204));
        songs.add(new Song("past_life", "past life", "Ariana Grande", 216));
        songs.add(new Song("hate_that_i_made_you_love_me", "hate that i made you love me", "Ariana Grande", 198));
        songs.add(new Song("the_cure", "the cure", "Olivia Rodrigo", 297));
        songs.add(new Song("wink_wink", "Wink Wink", "Charli xcx", 136));
        songs.add(new Song("lose_my_mind", "Lose My Mind (feat. Doja Cat)", "Don Toliver", 212));
        songs.add(new Song("drive", "Drive", "Ed Sheeran", 190));
        songs.add(new Song("just_keep_watching", "Just Keep Watching", "Tate McRae", 149));
        songs.add(new Song("messy", "Messy", "ROSE", 186));
        songs.add(new Song("main_theme_eu4", "Main Theme (From the Europa Universalis IV Soundtrack)", "Andreas Waldetoft", 272));
        songs.add(new Song("deep_space_travels", "Deep Space Travels", "Andreas Waldetoft", 450));
        songs.add(new Song("main_theme_allies", "Main Theme: Allies", "Andreas Waldetoft", 353));
        songs.add(new Song("operation_barbarossa", "Operation Barbarossa", "Andreas Waldetoft", 185));
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("musicbox.use")) { msg(sender, "&c你没有权限使用点歌系统。"); return true; }
        if (args.length == 0) { help(sender); return true; }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "list": list(sender); return true;
            case "play": addOrPlay(sender, args); return true;
            case "queue": queue(sender); return true;
            case "now": now(sender); return true;
            case "skip": skip(sender); return true;
            case "stop": stop(sender); return true;
            case "help": default: help(sender); return true;
        }
    }

    private void help(CommandSender s) {
        msg(s, "&b&lMusicBox &7点歌系统");
        msg(s, "&e/music list &7- 查看歌单");
        msg(s, "&e/music play <编号|id> &7- 点歌/加入队列");
        msg(s, "&e/music queue &7- 查看队列");
        msg(s, "&e/music now &7- 当前播放");
        msg(s, "&e/music skip &7- 切歌");
        msg(s, "&e/music stop &7- 停止播放并清空队列");
    }

    private void list(CommandSender s) {
        msg(s, "&b&lMusicBox 歌单 &7(" + songs.size() + " 首)");
        for (int i=0;i<songs.size();i++) {
            Song song = songs.get(i);
            msg(s, "&e" + (i+1) + ". &f" + song.title + " &7- " + song.artist + " &8(" + fmt(song.duration) + ", id: " + song.id + ")");
        }
    }

    private void addOrPlay(CommandSender s, String[] args) {
        if (args.length < 2) { msg(s, "&c用法：/music play <编号|id>"); return; }
        Song song = findSong(args[1]);
        if (song == null) { msg(s, "&c没找到这首歌。用 /music list 看编号。"); return; }
        String who = (s instanceof Player) ? s.getName() : "控制台";
        if (current == null) {
            broadcast("&d[MusicBox] &f" + who + " &7点播：&b" + song.display());
            playNow(song);
        } else {
            queue.add(song);
            broadcast("&d[MusicBox] &f" + who + " &7已加入队列：&b" + song.display() + " &7(排第 " + queue.size() + ")");
        }
    }

    private void queue(CommandSender s) {
        if (queue.isEmpty()) { msg(s, "&7队列为空。"); return; }
        msg(s, "&b&lMusicBox 队列");
        int i=1; for (Song song: queue) msg(s, "&e" + (i++) + ". &f" + song.display() + " &8(" + fmt(song.duration) + ")");
    }

    private void now(CommandSender s) {
        if (current == null) msg(s, "&7当前没有播放。");
        else msg(s, "&d[MusicBox] &7当前播放：&b" + current.display() + " &8(" + fmt(current.duration) + ")");
    }

    private void skip(CommandSender s) {
        if (!s.hasPermission("musicbox.admin")) { msg(s,"&c只有管理员可以切歌/停止。"); return; }
        if (current == null) { msg(s, "&7当前没有播放。"); return; }
        broadcast("&d[MusicBox] &7已切过：&b" + current.display());
        stopSound(current);
        playNext();
    }

    private void stop(CommandSender s) {
        if (!s.hasPermission("musicbox.admin")) { msg(s,"&c只有管理员可以切歌/停止。"); return; }
        stopAllSounds();
        queue.clear();
        current = null;
        if (nextTask != null) { nextTask.cancel(); nextTask = null; }
        broadcast("&d[MusicBox] &7播放已停止，队列已清空。");
    }

    private Song findSong(String q) {
        try {
            int n = Integer.parseInt(q);
            if (n >= 1 && n <= songs.size()) return songs.get(n-1);
        } catch (NumberFormatException ignored) {}
        String needle = q.toLowerCase(Locale.ROOT);
        for (Song s: songs) if (s.id.equalsIgnoreCase(needle)) return s;
        for (Song s: songs) if (s.title.toLowerCase(Locale.ROOT).contains(needle)) return s;
        return null;
    }

    private void playNow(Song song) {
        if (nextTask != null) { nextTask.cancel(); nextTask = null; }
        if (current != null) stopSound(current);
        current = song;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "execute as @a at @s run playsound " + song.sound() + " master @s ~ ~ ~ 100000 1 1");
        broadcast("&d[MusicBox] &7正在播放：&b" + song.display() + " &8(" + fmt(song.duration) + ")");
        nextTask = Bukkit.getScheduler().runTaskLater(this, this::playNext, (song.duration + 2L) * 20L);
    }

    private void playNext() {
        if (nextTask != null) { nextTask.cancel(); nextTask = null; }
        if (current != null) stopSound(current);
        current = null;
        Song next = queue.poll();
        if (next == null) { broadcast("&d[MusicBox] &7队列播放完毕。"); return; }
        playNow(next);
    }

    private void stopSound(Song song) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "stopsound @a master " + song.sound());
    }
    private void stopAllSounds() { for (Song s: songs) stopSound(s); }

    private void broadcast(String s) { Bukkit.broadcastMessage(color(s)); }
    private void msg(CommandSender s, String m) { s.sendMessage(color(m)); }
    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
    private String fmt(int sec) { return String.format(Locale.ROOT, "%d:%02d", sec/60, sec%60); }

    @Override public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return Arrays.asList("list","play","queue","now","skip","stop","help").stream().filter(x -> x.startsWith(args[0].toLowerCase(Locale.ROOT))).collect(Collectors.toList());
        if (args.length == 2 && args[0].equalsIgnoreCase("play")) return songs.stream().map(s -> s.id).filter(x -> x.startsWith(args[1].toLowerCase(Locale.ROOT))).collect(Collectors.toList());
        return Collections.emptyList();
    }
}
