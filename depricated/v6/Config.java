package greatthej.simplyteleport;

import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import org.apache.commons.lang3.ArraySorter;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.GsonBuilder;

//make config file for custom help message, join message, repeating message, tick interval, and to turn each of these items on or off
public class Config {
    // turn on/off certain messages
    private boolean helpMessage_active;
    private boolean helpMessagePages_Active;
    private boolean joinMessage_active;
    private boolean announcement_active;

    // announcement message repeat time (in seconds)
    private int announcement_repeatTime; // in seconds -> seconds*20 = tick time

    // messages
    private String helpMessage;
    //private ArrayList<String> helpMessagePage;
    private ArrayList<String> helpMessagePage;
    private int helpMessagePageLines;
    private String joinMessage;
    private String announcement;

    // config files

    private transient Path myfilepath = FabricLoader.getInstance().getConfigDir().resolve("simplyteleportConfig.json"); // ConfigFile
    private transient String filepath = myfilepath.toString();

    // get methods
    public boolean gethelpMessage_active() {
        return this.helpMessage_active;
    }

    public boolean gethelpMessagePages_active() {
        return this.helpMessage_active;
    }

    public boolean getjoinMessage_active() {
        return this.joinMessage_active;
    }

    public boolean getannouncement_active() {
        return this.announcement_active;
    }

    public int getAnnouncement_repeatTime() {
        return this.announcement_repeatTime;
    }

    public String gethelpMessage() {

        if(this.helpMessagePages_Active && this.helpMessagePage!=null) { //if help pages is active and the helpMessagePages aren't null
         return this.helpMessagePage.get(0);
        } else {
        return this.helpMessage;
        }
    }

    // public String[] gethelpMessagePageArray() {
    //     return this.helpMessagePage;
    // }

    public ArrayList<String> gethelpMessagePageArrayList() {
        //return this.helpMessagePage;
        
        // ArrayList<String> copy = new ArrayList<String>();
        // copy.add("abc");
        return HelpMessageToPages();
    }


    public String gethelpMessage(int page) {
        return this.helpMessagePage.get(page);
    }

    public String getjoinMessage() {
        return this.joinMessage;
    }

    public String getjoinMessage(String playerName) {
        injectPlayerName(playerName);
        return this.joinMessage;
    }

    public String getjoinMessage_PlayerName() {
        return this.joinMessage;
    }

    public String getAnnouncement() {
        return this.announcement;
    }

    public Config getConfig() {
        return this;
    }

    public Config reloadConfig() throws IOException {
        loadConfig();
        return this;
    }

    // to string method
    @Override
    public String toString() {
        return String.format(
                "{\n helpMessage_active=%s,\n helpMessage_Pages_active=%s, \n joinMessage_active=%s,\n announcement_active=%s,\n announcement_repeatTime=%s,\n helpMessage=%s,\n this.joinMessage=%s,\n helpMessage_Pages=%s, \n this.announcement=%s\n}",
                this.helpMessage_active, this.helpMessagePages_Active, this.joinMessage_active, this.announcement_active,
                this.announcement_repeatTime, this.helpMessage, this.helpMessagePage.toString(), this.helpMessagePageLines, this.joinMessage, this.announcement);
                //Arrays.toString(this.helpMessagePage)
    }

    // constructor
    public Config() {
    }

    public Config(boolean helpMessage_active, boolean helpMessagePages_Active, boolean joinMessage_active, boolean announcement_active,
            int announcement_repeatTime, String helpMessage, ArrayList<String> helpMessagePage, int helpMessagePageLines, String joinMessage, String announcement) {

        // toggles messages on/off
        this.helpMessage_active = helpMessage_active;
        this.helpMessagePages_Active=helpMessagePages_Active;
        this.joinMessage_active = joinMessage_active;
        this.announcement_active = announcement_active;

        // announcement message trigger time
        this.announcement_repeatTime = announcement_repeatTime;

        // Messages
        this.helpMessage = helpMessage;
        this.helpMessagePage=helpMessagePage;
        this.helpMessagePageLines = helpMessagePageLines;
        this.joinMessage = joinMessage;
        this.announcement = announcement;

    }

    // Support Classes

    public Config loadConfig() throws IOException {

        File config = new File(this.filepath);

        // check and see if config already exits; creates default one if not.
        if (config.createNewFile()) { // create new file if it didnt already exist. 
            System.out.println("No config file detected for simplyteleport mod. Generating config file...");
            initializeDefaultConfig(); // create file
            WriteFile();

            // check if file creation worked it worked
            if (checkFile()) {
                System.out.print(
                        "Successfully created config file with defaults. Change this in the /Config directory of your mod files!");
                return this;
            }

        } else { // read existing file
            System.out.println("File already exists. Loading config.");
            ReadFile();
            if(this.helpMessagePages_Active) { //create pages if help pages was active
                System.out.println("we reach here 285");
                HelpMessageToPages(); //creates pages at "§PageBreak§"
                if(helpMessagePageLines == 0) {
                    this.helpMessagePageLines=6;
                
                }
            }
            return this;
        }
        return this;
    }

    // So for the purposes of this Config, we will just be reading in the values
    // from a JSON file. I will initialize a basic file though to start.
    public Config initializeDefaultConfig() {
        this.helpMessage_active = true;
        this.helpMessagePages_Active=false;
        this.joinMessage_active = true;
        this.announcement_active = true;

        this.announcement_repeatTime = 60 * 5;

        // // var HelpCustom = Component.literal("=== CUSTOM SERVER HELP
        // ===\n").withStyle(ChatFormatting.GREEN)
        // .append(Component.literal("• Use /spawn to return to
        // safety.\n").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("• Use /msg <player> to
        // whisper.\n").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("Visit our website at:
        // ").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("example.com").withStyle(ChatFormatting.GREEN));

        //TODO:
        //I need to test this, and to make a way for someone to list ====how many pages / max pages===== there is
        //should I hard code this? Or make it a [page count] option?
        //create a way for a ====page 1/2==== to be listed for help pages


        //Automate the page thing.
        //set every line in the server help to the Help[] string array
        //In SimplyTeleport.java, if a player wants a page, it will directly call help[page-1]; 
        // and check that page is not 0, and that page-1 is not greater than help.length
        // so there will pages, its just possible to be only one page
        //be sure to make it to where this is listed on the mod page
        //hard code ====page 1/1====

        // test out build on actual server
        // if config file works appropriately, and disperses of errors adequately, and utilizes help page function succesffuly,
        // copy current build as pre-fin-3, upload  to git, and clean up code for packaging

        

        // a separate help list for ops? we'll see if requested. should set up my github/email to be alittle more interactive


        String defaultHelp ="§e================= SERVER HELP =================\n"+// how to color this though?
        "• §7Use §e/spawn §7to return to safety.\n" + 
                "• §7Use §e/home §7to return to home.\n" +
                "• §7Use §e/warp <§fWarp Name§e> §7to teleport to a warp.\n" +
                "• §7Use §e/warplist §7to see a list of warps.\n" +
                "• §7Use §e/setwarp <§fWarp Name§e> §7to create a warp.\n" +
                "• §7Use §e/delwarp <§fWarp Name§e> §7to delete a warp.\n" +
                "• §7Use §e/w <§fplayer§e> §7to whisper.\n" +
                "Visit our website at: " +
                "example.com";

        //this.helpMessage = "This is our custom help menu. /help for regular.";
        this.helpMessage = defaultHelp;
        this.helpMessagePage=null;//new ArrayList<>();
        this.helpMessagePageLines = 0;

        this.joinMessage = "§6Welcome to the Server,§e §PlayerName§§6! Enjoy your stay.\n§7Type §b/helpw §7to see available server commands.";

        this.announcement = "§6[Announcement] §eType §6/helpw §efor a list of useful commands!";

        return this;
    }

    // set methods
    public Config setConfig(boolean helpMessage_active, boolean helpMessagePages_active, boolean joinMessage_active, boolean announcement_active,
            int announcement_repeatTime, String helpMessage, ArrayList<String>helpMessagePage, int helpMessagePageLines, String joinMessage, String announcement) {

        // toggles messages on/off
        this.helpMessage_active = helpMessage_active;
        this.helpMessagePages_Active= helpMessagePages_active;
        this.joinMessage_active = joinMessage_active;
        this.announcement_active = announcement_active;

        // announcement message trigger time
        this.announcement_repeatTime = announcement_repeatTime;

        // Messages
        this.helpMessage = helpMessage;
        this.helpMessagePage=helpMessagePage;
        this.helpMessagePageLines = helpMessagePageLines;
        this.joinMessage = joinMessage;
        this.announcement = announcement;

        return this;
    }

    public Config setConfig(Config inputConfig) {

        // toggles messages on/off
        this.helpMessage_active = inputConfig.helpMessage_active;
        this.joinMessage_active = inputConfig.joinMessage_active;
        this.announcement_active = inputConfig.announcement_active;

        // announcement message trigger time
        this.announcement_repeatTime = inputConfig.announcement_repeatTime;

        // Messages
        this.helpMessage = inputConfig.helpMessage;
        this.helpMessagePageLines = inputConfig.helpMessagePageLines;
        this.joinMessage = inputConfig.joinMessage;
        this.announcement = inputConfig.announcement;

        return this;
    }

    public void WriteFile() {
        // 2. Initialize Gson (use setPrettyPrinting() to format it nicely)
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // 3. Write to the file
        try (FileWriter writer = new FileWriter(this.filepath)) {
            gson.toJson(this, writer);
            System.out.println("JSON successfully written to file.");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Config ReadFile() {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(this.filepath)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject(); // read JSON
            setConfig(gson.fromJson(jsonObject, Config.class)); // Set this.Config to the JSON
            System.out.println("JSON successfully Read from file.");
            return this; // return
        } catch (Exception e) { // return default config if errors
            System.err.println(e.getMessage()); // prints message for JSON exception
            e.printStackTrace(); // prints message for IO exception

            // return default Config because of issue
            System.out.println("Returning default system config due to error");
            initializeDefaultConfig();
            return this;
        }
    }

    public boolean checkFile() { // Config input_Config, String inputJSON + makes sure our config isn't null, or
                                 // isn't missing any important values as null values
        if (this.helpMessage_active == false && this.helpMessage_active == false && this.helpMessage_active == false
                && this.announcement_repeatTime == 0 && this.helpMessage == null && this.joinMessage == null
                && this.announcement == null) {
            return false; // fully null config
        }

        if ((this.helpMessage_active == true && this.helpMessage == null)
                || (this.joinMessage_active == true && this.joinMessage == null)
                || (this.announcement_active == true && this.announcement == null)
                || (this.announcement_active == true && this.announcement_repeatTime == 0)) {
            return false;
        }
        return true;
    }

    public String injectPlayerName(String name) {
        // replaces string §PlayerName§ with actual playername
        this.joinMessage = this.joinMessage.replace("§PlayerName§", name);
        this.helpMessage = this.helpMessage.replace("§PlayerName§", name);
        return this.joinMessage;
    }

    public String injectPlayerName_Help(String name) {
        // replaces string §PlayerName§ with actual playername
        this.helpMessage = this.helpMessage.replace("§PlayerName§", name);
        return this.helpMessage;
    }

    public ArrayList<String> HelpMessageToPages(){
        //this.helpMessagePage=this.helpMessage.split("§PageBreak§"); //break at §PageBreak§
        
        String[] HelpText_Lines=this.helpMessage.split("\n"); //break each line at page break
        String tempString="";
        ArrayList<String> HelpTextPages = new ArrayList<String>();
        int lines=0;
        String ServerHelpBanner="§e================= SERVER HELP =================";
        for(int i=0;i<HelpText_Lines.length;i++){ //lets fill in pages for every 5

            if(HelpText_Lines[i].equals(ServerHelpBanner)){ //skip if its the default help banner. Should I do .contains "server help" instead?
            //if(HelpText_Lines[i].contains("server help")) {
                continue;
            }

            lines++;

            //new line ammendment 
            if(lines==6 || i==HelpText_Lines.length-1){ //if on last line, don't add "new line"
                tempString+=HelpText_Lines[i];
            } else { 
                tempString+=HelpText_Lines[i]+"\n";
            }
            
            if(lines==7){ //reset string and create new page every 5 lines
                tempString+=HelpText_Lines[i]; //reset lines and string
                HelpTextPages.add(tempString); //add String to page 1
                lines=0;
                tempString=""; //reset lines and string
            } else if (i==HelpText_Lines.length-1 && tempString!=""){ //if on last line, add the page even if it has less than 5 lines
                HelpTextPages.add(tempString); //add String to page 1
                break; //exit loop
            }
        }

        //should I make lines an input value/optional?
        this.helpMessagePage=new ArrayList<>(HelpTextPages);
        //return this.helpMessageAL;
        // this.helpMessagePage=HelpTextPages.toArray(new String[0]); //without new String[0], would need to cast (String) from object every time i access the String
        return HelpTextPages;
    }

    // public String[] HelpMessageToPages(){
    //     //this.helpMessagePage=this.helpMessage.split("§PageBreak§"); //break at §PageBreak§
        
    //     String[] HelpText_Lines=this.helpMessage.split("\n"); //break each line at page break
    //     String tempString="";
    //     ArrayList<String> HelpTextPages = new ArrayList<String>();
    //     int lines=0;
        
    //     for(int i=0;i<HelpText_Lines.length;i++){ //lets fill in pages for every 5
    //         lines++;
    //         tempString+=HelpText_Lines[i];
    //         if(lines==5){ //reset string and create new page every 5 lines
    //             HelpTextPages.add(tempString); //add String to page 1
    //             lines=0;
    //             tempString=""; //reset lines and string
    //         }
    //     }

    //     this.helpMessagePage=HelpTextPages.toArray(new String[0]); //without new String[0], would need to cast (String) from object every time i access the String
    //     return this.helpMessagePage;
    // }

}