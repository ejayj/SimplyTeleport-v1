Simply Teleport first release! 

# SimplyTeleport
**Requires [Fabric API]([url](https://www.curseforge.com/minecraft/mc-mods/fabric-api)) 0.169.4+26.3!**

## About
Welcome to SimplyTeleport! This is a Fabric Vanilla+ Minecraft mod I've created just to add some pretty essential commands to the game. I did not see a lot of options for the newer Minecraft versions, do I've decided to develop one myself. If you have any problems, please email me at greatthej@gmail.com.

## Commands
/spawn - Teleports you to spawn
/home - Teleports you to the home where your bed point is!
/warp <warpname> - Teleports you to the warp of your choice
/warplist - Provides a list of available warps
/delwarp - Deletes a warp
/setwarp - Creates a warp
/helpw - Gives a list of custom commands
/reloadHelpwConfig - Reloads the custom HelpW Config (Useful for customizing the Help/Welcome/Announcement Messages)

## Setup
1. Run your Fabric server once so the proper folders and files generate! (Click [here ](https://docs.fabricmc.net/players/installing-fabric/macos)for how to install a [Fabric server](http://fabricmc.net/use/installer/))
2. Be sure to download the latest Fabric API for 26.3 into your mods folder 
(Current version is [[26.3] Fabric APi 0.169.4+26.3 ](https://www.curseforge.com/minecraft/mc-mods/fabric-api)as of writing)
3. Place the simplyteleport.java mod file in your mods folder and run your server once. 
4. Run the server one more time, and you should see a custom welcome message. By running the server, this will generate the the SimplyteleportConfig.json file for you to now edit. A warplist.txt file will also be generated to keep a list of warps, but I do not recommend editing this in anyway as it may break the mod.
5. You can edit the SimplyteleportConfig.json file in your /config folder. Use /reloadHelpwConfig to see your changes live while in server.  

**See below for how to use the config file** 

## Config
To use the config file, here are the fields to understand. Also note, it fully utilizes the '§' Minecraft colors!

  "helpMessage_active" - Activates the custom /helpw command. Defalt Value: true
  "helpMessagePages_Active" - Divides your /helpw into pages if necessary, 6 lines per page. Default Value: false
  "joinMessage_active" - Activates a custom join message! Default Value: true
  "announcement_active" - Activates a repeating announcement message! Default Value: true
  "announcement_repeatTime" - Sets the repeat time for you announcement message in seconds. Default value: 300 (every 5 minutes)
  "helpMessage" - Your custom helpMessage. By default it includes the commands you need. Be sure to end every line with \n [Example] - "Type /rasengan for a powerful attack!\n Use §e/teleport §4<player> §eto teleport a player."
  Notice the §e symbols to denote a change in color!

  "helpMessagePageLines" - Divides your help message into the amount of pages of your choice! Default Value: 0 (or 6 if you have helpmessage pages active)
  "joinMessage" - Your custom join message! Insert the '§PlayerName§' token to insert the joining player's name. [Example] - "Welcome §PlayerName§!"
  "announcement" - Your custom announcement message! Useful to remind players of the /helpw command!

## Problems or issues?
Email me on my github if you run into any issues! Eventually, I will make a forum to make it easier to contact me for issues :)

## License

This is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.


## Planned Features and Updates:
- Warp Descriptors [Created by, Date/Time Created, Player Made Description]
- Make "/help warp" more descriptive
- Create "§MaxPage§" or "§CurrentPage§" injectors for creating custom help messages in the config file
- Create a separate help list for ops? [Only if requested by users]
- Create a forum for any encountered bugs on my page
- Create a fabric and paper plugin version of the mod!
