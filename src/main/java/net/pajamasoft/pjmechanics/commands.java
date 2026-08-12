package net.pajamasoft.pjmechanics;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.UUID;

import static net.pajamasoft.pjmechanics.PJMechanics.inMenu;

public class commands implements CommandExecutor {

    PJMechanics mech;
    commands(PJMechanics mech){
        this.mech = mech;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        try {
            if(sender instanceof Player p){
                if(p.isOp()) {
                    if (args.length == 0) {
                        mech.openMenu(p);
                    }
                }
            }
            if(sender instanceof ConsoleCommandSender console){
                if(args[0].equalsIgnoreCase("reload")){
                    mech.config = YamlConfiguration.loadConfiguration(mech.file);
                    mech.config.options().copyDefaults(true);
                    mech.loadSettings();
                    console.sendMessage("Reloaded config!");
                    for(UUID id:inMenu)
                        mech.openMenu(Bukkit.getPlayer(id));
                }
            }

            return true;
        }catch(Exception ex){
           return false;
        }
    }

}
