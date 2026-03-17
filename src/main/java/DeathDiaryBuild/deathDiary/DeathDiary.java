package DeathDiaryBuild.deathDiary;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import java.io.File;
import java.io.IOException;
import java.util.*;

@SuppressWarnings("ALL")
public final class DeathDiary extends JavaPlugin implements Listener {
    private Map<Player,ItemStack> names = new HashMap<>();
    private int bar = 0;
    private int bar2 = 0;
    public ArrayList<String> eye_user = new ArrayList<>(100000);
    private String PlayerName= "";
    private String causeOfDeath= "";
    private Long time_mult;
    private Long long_time;
    private Player victim;
    private ItemStack ID = new ItemStack(Material.PAPER);
    private ItemMeta ID_meta = ID.getItemMeta();
    private ShapedRecipe recipe;
    private final PotionEffect poison = new PotionEffect(PotionEffectType.POISON,20,2);
    private final PotionEffect wither = new PotionEffect(PotionEffectType.WITHER,20,2);
    private final PotionEffect starve = new PotionEffect(PotionEffectType.HUNGER,160,255);
    private final PotionEffect darkness = new PotionEffect(PotionEffectType.DARKNESS,20000,2);
    private final PotionEffect mining_fatigue = new PotionEffect(PotionEffectType.MINING_FATIGUE,20000,2);
    private boolean allow_heart_attack;
    private boolean allow_burns;
    private boolean allow_asphyxiation;
    private boolean allow_poison;
    private boolean allow_starvation;
    private boolean allow_frostbite;
    private boolean allow_accidental_dead;
    private boolean allow_explosion;
    private boolean allow_big_explosion;
    private boolean allow_very_big_explosion;
    private boolean allow_impalement;
    private boolean allow_fall;
    private boolean allow_compression;
    private boolean allow_disease;
    private boolean allow_custom_book;

    @Override
    public void onEnable() {
        createConfig();
        saveDefaultConfig();
        FileConfiguration config = getConfig();
        allow_heart_attack=config.getBoolean("allow_heart_attack");
        allow_burns=config.getBoolean("allow_burns");
        allow_asphyxiation=config.getBoolean("allow_asphyxiation");
        allow_poison=config.getBoolean("allow_poison");
        allow_starvation=config.getBoolean("allow_starvation");
        allow_frostbite=config.getBoolean("allow_frostbite");
        allow_accidental_dead=config.getBoolean("allow_accidental_dead");
        allow_explosion=config.getBoolean("allow_explosion");
        allow_big_explosion=config.getBoolean("allow_big_explosion");
        allow_very_big_explosion=config.getBoolean("allow_very_big_explosion");
        allow_impalement=config.getBoolean("allow_impalement");
        allow_fall=config.getBoolean("allow_fall");
        allow_compression=config.getBoolean("allow_compression");
        allow_disease=config.getBoolean("allow_disease");
        allow_custom_book= config.getBoolean("allow_custom_book");
        getServer().getPluginManager().registerEvents(this, this);
        ItemManager.CreateDeathDiary();
        recipe = new ShapedRecipe(new NamespacedKey(this,"DeathDiary"), ItemManager.DeathDiary);
        recipe.shape("NWN","SBS","NNN");
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('W', Material.WHITE_DYE);
        recipe.setIngredient('S', Material.NETHER_STAR);
        recipe.setIngredient('B', Material.WRITABLE_BOOK);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(sender!=null){
            if(command.getName().equalsIgnoreCase("remove-recipe")){
                if(sender.hasPermission("deathnote.removerecipe")){
                    sender.sendMessage("§4Recipe Removed!");
                    Bukkit.removeRecipe(recipe.getKey());
                    return true;
                }
            }

            if(command.getName().equalsIgnoreCase("add-recipe")){
                Bukkit.removeRecipe(recipe.getKey());
                if(sender.hasPermission("deathnote.addrecipe")){
                    sender.sendMessage("§aRecipe Added!");
                    Bukkit.addRecipe(recipe);
                    return true;
                }
            }
            if(command.getName().equalsIgnoreCase("givediary")){
                if(sender.hasPermission("deathnote.givediary")&&args.length>0){
                    sender.sendMessage(ChatColor.BOLD+""+ChatColor.RED+"Death's Diary Has Been Dropped!");
                    Objects.requireNonNull(Bukkit.getPlayer(args[0])).getInventory().addItem(ItemManager.DeathDiary);

                }
                else if (args.length == 0){
                    sender.sendMessage(ChatColor.BOLD+""+ChatColor.RED+"Input a Name!");
                }
                return true;
            }
            if(command.getName().equalsIgnoreCase("removediary")){
                if(sender.hasPermission("deathnote.removediary")&&args.length>0){
                    Objects.requireNonNull(Bukkit.getPlayer(args[0])).getInventory().removeItem(ItemManager.DeathDiary);
                    sender.sendMessage(ChatColor.BOLD+""+ChatColor.RED+"That Person No Longer Has The Diary!");
                }
                else if (args.length == 0){
                    sender.sendMessage(ChatColor.BOLD+""+ChatColor.RED+"Input a Name!");
                }
                return true;

            }


            if(command.getName().equalsIgnoreCase("give-death-eyes")){
                if(sender.hasPermission("deathnote.givedeatheyes")){
                    sender.sendMessage("§aThat Player Now inherently knows the names of people they observe!");
                    ChooseEyeUser(sender,args);
                }
                return true;
            }

            if(command.getName().equalsIgnoreCase("remove-death-eyes")){
                if(sender.hasPermission("deathnote.removedeatheyes")){
                    sender.sendMessage("§aThat person no longer has that power!");
                    RemoveEyeUser(sender,args);
                }
                return true;
            }
            if(command.getName().equalsIgnoreCase("renote")&&allow_custom_book){
                Player player = (Player) sender;
                String color = "";
                if(args.length>0&&!args[1].isBlank()||!args[1].isEmpty()){
                    if(args[1].equalsIgnoreCase("green")){
                        color ="&a";
                    }
                    else if(args[1].equalsIgnoreCase("blue")){
                        color ="&9";
                    }
                    else if(args[1].equalsIgnoreCase("aqua")){
                        color ="&b";
                    }
                    else if(args[1].equalsIgnoreCase("red")){
                        color ="&c";
                    }
                    else if(args[1].equalsIgnoreCase("purple")){
                        color ="&d";
                    }
                    else if(args[1].equalsIgnoreCase("yellow")){
                        color ="&e";
                    }
                    else if(args[1].equalsIgnoreCase("gold")){
                        color ="&6";
                    }
                    else if(args[1].equalsIgnoreCase("black")){
                        color ="&0";
                    }
                    else if(args[1].equalsIgnoreCase("white")){
                        color = "&f";
                    }
                    else if(args[1].equalsIgnoreCase("darkblue")){
                        color = "&1";
                    }
                    else if(args[1].equalsIgnoreCase("darkgreen")){
                        color = "&2";
                    }
                    else if(args[1].equalsIgnoreCase("darkaqua")){
                        color = "&3";
                    }
                    else if(args[1].equalsIgnoreCase("darkred")){
                        color = "&4";
                    }
                    else if(args[1].equalsIgnoreCase("darkpurple")){
                        color = "&5";
                    }
                    ItemMeta itemMeta = player.getInventory().getItemInMainHand().getItemMeta();
                    List<String> lore =itemMeta!=null ? itemMeta.getLore(): null;
                    if(lore != null && player.getInventory().getItemInMainHand().getType().equals(Material.WRITABLE_BOOK)){
                        if(lore.getFirst().equals(ItemManager.DeathDiary.getItemMeta().getLore().getFirst())||lore.getFirst().equals("            ")){
                            ItemStack item = player.getInventory().getItemInMainHand();
                            itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&',color)+args[0]);
                            lore.set(0,"            ");
                            itemMeta.setLore(lore);
                            item.setItemMeta(itemMeta);
                            player.playSound(player,Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1,0.5f);
                        }
                    }
                    else if(!player.getInventory().getItemInMainHand().getType().equals(Material.WRITABLE_BOOK)){
                        player.sendMessage(ChatColor.RED+"You Can Only Change The Name Of The Diary When Its Not Signed Yet!");
                    }
                }
                else{
                    sender.sendMessage(ChatColor.RED+"Customisation Is Not Enabled!");
                }
            }
        }
        return true;
    }

    public void ChooseEyeUser(CommandSender sender, String[] args){
        if(sender!=null){
            Player psender = (Player) sender;
            if(args.length>0&&Bukkit.getServer().getPlayer(args[0])!=null&& Objects.requireNonNull(Bukkit.getServer().getPlayer(args[0])).isOnline()){
                eye_user.add(args[0]);
                Bukkit.getServer().getPlayer(args[0]).setMaxHealth(10);
                Bukkit.getServer().getPlayer(psender.getName()).setHealth(10);
            }
            else{
                eye_user.add(psender.getName());
                Bukkit.getServer().getPlayer(psender.getName()).setMaxHealth(10);
                Bukkit.getServer().getPlayer(psender.getName()).setHealth(10);
            }
        }
    }
    public void RemoveEyeUser(CommandSender sender, String[] args){
        if(sender!=null){
            Player psender = (Player) sender;
            if(args.length>0&&Bukkit.getServer().getPlayer(args[0])!=null&& Objects.requireNonNull(Bukkit.getServer().getPlayer(args[0])).isOnline()){
                eye_user.remove(args[0]);
                Bukkit.getServer().getPlayer(args[0]).setMaxHealth(20);
                Bukkit.getServer().getPlayer(args[0]).setHealth(20);
            }
            else{
                eye_user.remove(psender.getName());
                Bukkit.getServer().getPlayer(psender.getName()).setMaxHealth(20);
                Bukkit.getServer().getPlayer(psender.getName()).setHealth(20);
            }
        }


    }
    @EventHandler
    public void onPlayerEditBook(PlayerInteractEvent e) {
        List<String> get_player_lore;
        ItemStack itemStack =names.get(e.getPlayer());
        if(itemStack!=null&&itemStack.getItemMeta()!=null){
             get_player_lore=itemStack.getItemMeta().getLore();
        }
        else{
            get_player_lore = new ArrayList<>();
        }
        if(e.getItem()!=null&&e.getItem().getType().equals(Material.WRITTEN_BOOK)) {
            BookMeta itembookmeta = (BookMeta) e.getItem().getItemMeta();
            List<String> booklore = itembookmeta!=null ? itembookmeta.getLore(): null;
            if(booklore!=null&&(itembookmeta.getLore().getFirst().equals(ItemManager.bookMeta.getLore().getFirst()))||itembookmeta.getLore().getFirst().equals("            ")){
                    String bookPage = itembookmeta.getPage(1);
                    ArrayList<String> id_lore = new ArrayList<>(get_player_lore);
                    //When "after" is used when it comes to choosing the time of death
                    if(bookPage.contains("will die from")&&bookPage.contains("after")&&!bookPage.contains("within")&&!bookPage.contains("in")){
                        String[] parts = bookPage.split("will die from");
                        String[] death_details = parts[1].split("after");
                        String[] time = death_details[1].split(" ");
                        if(bookPage.contains("seconds")|| bookPage.contains("second")){
                            time_mult=20L;
                        }
                        else if(bookPage.contains("minutes")|| bookPage.contains("minute")){
                            time_mult=1200L;
                        }
                        else if(bookPage.contains("hours")|| bookPage.contains("hour")){
                            time_mult=72000L;

                        }
                        PlayerName = parts[0].trim();
                        causeOfDeath = death_details[0].trim();
                        try{
                            long_time = Long.parseLong(time[1])*time_mult;
                            if(e.getPlayer().getInventory().contains(names.get(e.getPlayer()))&&id_lore.contains(PlayerName)){
                                SearchVictim();
                                ChooseDeathType(e);

                            }
                            else{
                                e.getPlayer().sendMessage("§4ID Not Found!");
                            }
                        }
                        catch (NumberFormatException ex) {
                            long_time = 800L;
                            SearchVictim();
                            ChooseDeathType(e);

                        }

                    }
                    //When "in" is used when it comes to choosing the time of death
                    else if(bookPage.contains("will die from")&&!bookPage.contains("after")&&!bookPage.contains("within")&&bookPage.contains("in")&&Bukkit.getPlayer(PlayerName) != null){
                        String[] parts = bookPage.split("will die from");
                        String[] death_details = parts[1].split("in");
                        String[] time = death_details[1].split(" ");
                        if(bookPage.contains("seconds")|| bookPage.contains("second")){
                            time_mult=20L;
                        }
                        else if(bookPage.contains("minutes")|| bookPage.contains("minute")){
                            time_mult=1200L;
                        }
                        else if(bookPage.contains("hours")|| bookPage.contains("hour")){
                            time_mult=72000L;

                        }
                        PlayerName = parts[0].trim();
                        causeOfDeath = death_details[0].trim();
                        try{
                            long_time = Long.parseLong(time[1])*time_mult;
                            if(!PlayerName.equals("everyone")&&e.getPlayer().getInventory().contains(names.get(e.getPlayer()))&&id_lore.contains(PlayerName)){
                                SearchVictim();
                                ChooseDeathType(e);

                            }
                            else{
                                e.getPlayer().sendMessage("§4ID Not Found!");
                            }

                        } catch (NumberFormatException ex) {
                            long_time = 800L;

                        }
                        SearchVictim();
                        ChooseDeathType(e);
                    }
                    //When there is only a cause of death and name in the book
                    else if(bookPage.contains("will die from")&&!bookPage.contains("after")&&!bookPage.contains("in")&&!bookPage.contains("within")&&Bukkit.getPlayer(PlayerName) != null){
                        String[] parts = bookPage.split("will die from");
                        PlayerName = parts[0].trim();
                        causeOfDeath = parts[1].trim();
                        if(!PlayerName.equals("everyone")&&e.getPlayer().getInventory().contains(names.get(e.getPlayer()))&&id_lore.contains(PlayerName)){
                            SearchVictim();
                            long_time = 800L;
                            ChooseDeathType(e);
                        }
                        else{
                            e.getPlayer().sendMessage("§4ID Not Found!");
                        }



                    }
                    //When there is only a name in the book
                    else if(!bookPage.contains("will die from")&&!bookPage.contains("after")&&!bookPage.contains("in")&&!bookPage.contains("within")&&Bukkit.getPlayer(PlayerName) != null){
                        PlayerName = bookPage.trim();
                        if(e.getPlayer().getInventory().contains(names.get(e.getPlayer()))&&id_lore.contains(PlayerName)){
                            SearchVictim();
                            long_time = 800L;
                            Bukkit.getScheduler().runTaskLater(this, () -> {
                                if (!victim.isDead()) {
                                    victim.setHealth(0);
                                }


                            }, long_time);
                        }
                        else{
                            e.getPlayer().sendMessage("§4ID Not Found!");
                        }
                    }
                    e.getItem().setType(Material.WRITABLE_BOOK);

            }
            else{
                e.getItem().setType(Material.WRITABLE_BOOK);
                e.getPlayer().sendMessage("§4Wrong Title!");
                e.getPlayer().playSound(e.getPlayer(), Sound.BLOCK_END_PORTAL_SPAWN,0.5f,0.5f);
            }

        }





    }

    public void SearchVictim(){
        Player player = Bukkit.getPlayer(PlayerName);
        if(player!=null&&player.isOnline()&&!player.isDead()){
            victim=Bukkit.getPlayer(PlayerName);
        }
    }
    public void ClearSurvivability(){
        victim.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
        victim.removePotionEffect(PotionEffectType.REGENERATION);
        victim.removePotionEffect(PotionEffectType.RESISTANCE);
        victim.getInventory().clear();
    }
    public void ChooseMassDeathType(){
        if (causeOfDeath.equals("Meteor Shower")) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        Location nearplayer = player.getLocation().add(5f, 50f, 5f);
                        FallingBlock meteor = player.getWorld().spawnFallingBlock(nearplayer, Material.DEEPSLATE.createBlockData());
                        meteor.setVelocity(new Vector(0, -1, 0));
                        meteor.setVisualFire(true);
                        Bukkit.getScheduler().runTaskLater(DeathDiary.this, () -> {
                            meteor.getWorld().createExplosion(meteor.getLocation(), 20f);
                            meteor.remove();


                        }, 36L);

                    }

                }
            }.runTaskTimer(this, 0L, 120L);
        }

    }

    public void ChooseDeathType(PlayerInteractEvent e) {
        if (causeOfDeath.isEmpty() || causeOfDeath.equals("heart attack")&&allow_heart_attack) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!victim.isDead()) {
                    victim.setHealth(0);
                }


            }, long_time);

        }
        else if (!allow_heart_attack) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.matches("burns")&&!victim.isDead()&& allow_burns){
            Bukkit.getScheduler().runTaskLater(this, () -> {
                victim.setFireTicks(100000000);
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        ClearSurvivability();
                        victim.damage(1);
                        victim.getLocation().getBlock().setType(Material.FIRE);
                        if (victim.isDead()) {
                            cancel();
                        }
                    }
                }.runTaskTimer(this, 0L, 20L);
            }, long_time);

        }
        else if (!allow_burns) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.matches("frostbite") && !victim.isDead()&&allow_frostbite) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                ClearSurvivability();
                victim.setFreezeTicks(1000000000);
                victim.damage(2);
            },long_time);


        }
        else if (!allow_frostbite) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("starvation") && !victim.isDead()&&allow_starvation) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }
                    ClearSurvivability();
                    victim.addPotionEffect(starve);
                    victim.damage(1);
                }
            }.runTaskTimer(this, 0L, 20L), long_time);


        }
        else if (!allow_starvation) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.startsWith("poison") && !victim.isDead()&&allow_poison) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }
                    ClearSurvivability();
                    victim.addPotionEffect(poison);
                    victim.addPotionEffect(wither);
                }
            }.runTaskTimer(this, 0L, 20L), long_time);

        }
        else if (!allow_poison) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.startsWith("asphyxiation") && !victim.isDead()&&allow_asphyxiation) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                Location below_player1 = victim.getLocation().subtract(0, 1, 0);
                Location below_player2 = victim.getLocation().subtract(0, 2, 0);
                Location below_player3 = victim.getLocation().subtract(0, 3, 0);
                Location above_player2 = victim.getLocation();
                victim.setWalkSpeed(0);
                below_player1.getBlock().setType(Material.AIR);
                below_player2.getBlock().setType(Material.AIR);
                below_player3.getBlock().setType(Material.AIR);
                victim.teleport(below_player3);
                ClearSurvivability();
                victim.addPotionEffect(darkness);
                victim.addPotionEffect(mining_fatigue);
                above_player2.getBlock().setType(Material.GRASS_BLOCK);
                below_player1.getBlock().setType(Material.WATER);
                victim.setWalkSpeed(0.2f);
            }, long_time);
        }
        else if (!allow_asphyxiation) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("accidental death") && !victim.isDead()&&allow_accidental_dead) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }
                    ClearSurvivability();
                    victim.setHealth(1);
                }
            }.runTaskTimer(this, 0L, 20L), long_time);


        }
        else if (!allow_accidental_dead) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("explosion") && !victim.isDead()&&allow_explosion) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                ClearSurvivability();
                victim.getWorld().createExplosion(victim.getLocation(), 10.0f);
            }, long_time);




        }
        else if (!allow_explosion) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("big explosion") && !victim.isDead()&&allow_big_explosion) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                ClearSurvivability();
                victim.getWorld().createExplosion(victim.getLocation(), 50.0f);
            }, long_time);



        }
        else if (!allow_big_explosion) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("very big explosion") && !victim.isDead()&&allow_very_big_explosion) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                ClearSurvivability();
                victim.getWorld().createExplosion(victim.getLocation(), 100.0f);
            }, long_time);



        }
        else if (!allow_very_big_explosion) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("impalement") && !victim.isDead()&&allow_impalement) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }

                    Location above = victim.getLocation().add(0, 4, 0);
                    ClearSurvivability();
                    FallingBlock dripstone = above.getBlock().getWorld().spawnFallingBlock(above, Material.POINTED_DRIPSTONE.createBlockData());
                    dripstone.canHurtEntities();
                    dripstone.setDamagePerBlock(100);


                }
            }.runTaskTimer(this, 0L, 20L), long_time);



        }
        else if (!allow_impalement) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("fall") && !victim.isDead()&&allow_fall) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                ClearSurvivability();
                victim.teleport(victim.getLocation().add(0,300,0));
            }, long_time);



        }
        else if (!allow_fall) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("compression") && !victim.isDead()&&allow_compression) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }

                    Location above = victim.getLocation().add(0, 4, 0);
                    ClearSurvivability();
                    FallingBlock anvil = above.getBlock().getWorld().spawnFallingBlock(above, Material.ANVIL.createBlockData());
                    anvil.canHurtEntities();
                    anvil.setDamagePerBlock(100);


                }
            }.runTaskTimer(this, 0L, 20L), long_time);


        }
        else if (!allow_compression) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
        else if (causeOfDeath.equals("disease") && !victim.isDead()&&allow_disease) {
            Bukkit.getScheduler().runTaskLater(this, () -> new BukkitRunnable() {
                @Override
                public void run() {
                    if (victim.isDead()) {
                        cancel();
                    }
                    ClearSurvivability();
                    victim.addPotionEffect(wither);



                }
            }.runTaskTimer(this, 0L, 20L), long_time);
        }
        else if (!allow_disease) {
            e.getPlayer().sendMessage(ChatColor.RED+"This Death Type is Not Enabled!");
        }
    }


    @EventHandler
    public void StealID(PlayerToggleSneakEvent e){
        if(e.getPlayer().getInventory().contains(ItemManager.DeathDiary)){
            ArrayList<String> id_lore = new ArrayList<>();
            if(!e.getPlayer().getInventory().contains(ID)){
                id_lore.add(e.getPlayer().getName());
                ID_meta.setLore(id_lore);
                ID_meta.setDisplayName("ID");
                ID.setItemMeta(ID_meta);
                e.getPlayer().getInventory().addItem(ID);
                names.put(e.getPlayer(),ID);
            }
            new BukkitRunnable(){
                @Override
                public void run(){
                    if(e.getPlayer().isSneaking()){
                        for(Entity entity: e.getPlayer().getWorld().getNearbyEntities(e.getPlayer().getLocation(), 2f,2f,2f)){
                            if(entity instanceof Player player&&!entity.equals(e.getPlayer())){
                                if(bar!=100){
                                    bar+=20;
                                }
                                else{
                                    e.getPlayer().getInventory().removeItem(ID);
                                    if(!id_lore.contains(player.getName())){
                                        id_lore.add(player.getName());
                                    }
                                    ID_meta.setLore(id_lore);
                                    ID.setItemMeta(ID_meta);
                                    e.getPlayer().getInventory().addItem(ID);
                                    names.put(e.getPlayer(),ID);
                                    e.getPlayer().sendMessage("§a ID Acquired");
                                    e.getPlayer().playSound(e.getPlayer(), Sound.ENTITY_PLAYER_LEVELUP,1.0f,1.0f);
                                    bar=0;
                                    cancel();
                                }
                            }
                        }
                    }
                }
            }.runTaskTimer(this,0,20);
        }

    }


    @EventHandler
    public void DeathEyes(PlayerJoinEvent j){
        new BukkitRunnable(){
            @Override
            public void run(){
                for(Entity entity: j.getPlayer().getWorld().getNearbyEntities(j.getPlayer().getLocation(), 20f,20f,20f)){
                    if(entity instanceof Player player&&!entity.equals(j.getPlayer())){
                        if(eye_user.contains(j.getPlayer().getName())&&j.getPlayer().getInventory().contains(ItemManager.DeathDiary)&&j.getPlayer().getInventory().contains(names.get(j.getPlayer()))){
                            ID = names.get(j.getPlayer());
                            ID_meta =names.get(j.getPlayer()).getItemMeta();
                            ArrayList<String> id_lore = new ArrayList<>();
                            if(ID_meta!=null&&ID_meta.getLore()!=null){
                                 id_lore= new ArrayList<>(ID_meta.getLore());
                            }
                            RayTraceResult rayTraceResult = j.getPlayer().getWorld().rayTraceEntities(j.getPlayer().getEyeLocation().add(j.getPlayer().getEyeLocation().getDirection().multiply(1)), j.getPlayer().getEyeLocation().getDirection(), 20.0);
                            if(bar2!=2){
                                if(rayTraceResult!=null){
                                    if(Objects.equals(rayTraceResult.getHitEntity(), player)) {
                                        bar2++;
                                        j.getPlayer().sendMessage(""+bar2);
                                    }
                                }
                            }
                            else if(names.containsKey(j.getPlayer())&&j.getPlayer().getInventory().contains(ID)){
                                j.getPlayer().getInventory().removeItem(ID);
                                if(!id_lore.contains(player.getName())){
                                    id_lore.add(player.getName());
                                }
                                ID_meta.setLore(id_lore);
                                ID.setItemMeta(ID_meta);
                                j.getPlayer().getInventory().addItem(ID);
                                names.put(j.getPlayer(),ID);
                                j.getPlayer().sendMessage("§a ID Acquired");
                                j.getPlayer().playSound(j.getPlayer(),Sound.ENTITY_PLAYER_LEVELUP,1.0f,1.0f);
                                bar2=0;
                            }
                        }
                    }
                }
            }


        }.runTaskTimer(this,0,20);

    }

    public void createConfig(){
        File configf = new File(getDataFolder(), "config.yml");
        if(!configf.exists()){
            configf.getParentFile().mkdirs();
            saveResource("config.yml", false);

        }
        FileConfiguration config = new YamlConfiguration();
        try{
            config.load(configf);
        }
        catch (InvalidConfigurationException | IOException e) {
            e.printStackTrace();
        }
        Bukkit.getServer().getConsoleSender().sendMessage(""+getDataFolder());
    }

}