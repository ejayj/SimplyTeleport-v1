package greatthej.simplyteleport;
//import static greatthej.simplyteleport.WarpDocs.warp_dict;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.RandomAccessFile;
import java.util.Collections;
import net.fabricmc.loader.api.FabricLoader;

//TODO:

//Set Up the flow:
// 1 Load/check for file upon mod initialization - check for dupes and rewrite them -> Save file as ArrayList - > Write ArrayList to file to reformate file
// STOP!!! Will ArrayList to File ensure the format is the same as what I need to CheckFile? enure this.
// 2 then, when someone runs SetWarp -> Check ArrayList for Dupes, give error or just append? Just append. -> Add to ArrayList -> ArrayListTo File
// Repeat same for Delete Warp -> Check ArrayList for Dupes, rewrite if needed, -> Delete from Array List -> Save ArrayList to File
//3 Loadwarp just getsindedx of ArrayList char, and returns index so you can get warp coordinates


// Final methods for Main minecraft Get/Set warp, Del Warp; Before copying into mod file.
//^^ This seems to be done?
// Once this flow is done, place this in mod package as separate file.

//check in mod

//done
//Vec3 to String Array and Vice Versa -> Done -> Vec3toArray and ArraytoVec3
// CheckDuplicates -> done -> CheckDuplicates()
// SetWarp -> done -> SetWarp
// DeleteWarp -> Done -> DeleteWarp
// LoadWarp - done -> FindWarpCords
// ArrayListToFile -> done -> WriteWarpDictToFile
//Get Warps
class WarpDocs {
    private static String filename_input = "warplist.txt";
    private static String config_file = "simplyteleport.txt";

    // do not update this
    private static Path myfilepath = FabricLoader.getInstance().getConfigDir().resolve(filename_input);
    private static String filename = myfilepath.toString();
    private static ArrayList<String[]> warp_dict = new ArrayList<String[]>();

    private static boolean FirstRun = true;

    public static boolean get_FirstRun() {
        return WarpDocs.FirstRun;
    }

    public static void set_FirstRun(boolean Run) {
        WarpDocs.FirstRun = Run;
    }

    public static Path get_FilePath() {
        return WarpDocs.myfilepath;
    }

    public static String get_FilePathString() {
        return WarpDocs.filename;
    }

    public static ArrayList<String[]> get_Warp_Dict() {
        return WarpDocs.warp_dict;
    }

    public static void set_Warp_Dict(ArrayList<String[]> inputDict) {
        WarpDocs.warp_dict = inputDict;
    }

}

public class Support extends WarpDocs {

    // update this as needed
    // String filename = "warplist.txt";
    // String filename_input = "warplist.txt";

    // //do not update this
    // Path myfilepath=get_FilePath();
    // String filename=get_FilePathString();
    // //ArrayList<String[]> warp_dict = WarpDocs.get_Warp_Dict();

    // boolean FirstRun = true;

    public static void main(String[] args) {

        // Support instance = new Support(); //necessary is directly calling non-static
        // methods.
        // initialize();
        // Find_or_CreateFile();
        // ReadFile();
        // WriteFile();

        // SavePos(filename, "Warp A", "1,2,3");

        // String filename = "filename.txt";
        // tring warp_sel = "a";
        ; // allows running of non-static methods. [classname] instance = new //
          // [ClassName]();
          // String result = instance.CheckFile(filename); // will create a buffer method
          // so i can eliminate filename
          // System.out.println(result);

        // instance.PrintArrayList();
        // var test = instance.FindWarpCords(warp_sel);
        // System.out.println(test); /// requires to string func. eventually make to vec
        // var warpcords = instance.FindWarpCords(warp_sel);
        // System.err.println(Arrays.toString(warpcords));
        // instance.PrintArrayList();
        // instance.GetArrayCoordinates(null);
        // int index = instance.findWarpIndex("abc");
        // String[] warpchoice = warp_dict.get(index);
        // instance.ReturnArrayCords();
        // instance.WriteWarpDictToFile(filename);

        // instance.DeleteWarp("WarpA");
        // instance.WriteWarpDictToFile(filename);
        // String[] new_Warp = { "TestWarp", "24.2", "32.4", "32.3" };
        // instance.SetWarp(new_Warp);
    }

    public static void initialize() { // forgot the purpose of this. I think it was to do a check file, but
                                      // writewarpdicttofile is automatically checking file
        boolean FirstRun = WarpDocs.get_FirstRun();
        Path myfilepath = WarpDocs.get_FilePath();
        String filename = WarpDocs.get_FilePathString();

        if (FirstRun) {
            // temp setting
            // String[] new_Warp = { "TestWarp", "24.2", "32.4", "32.3" };
            // warp_dict.add(new_Warp);

            // Find or create file
            try {
                // create if it does not exist
                if (Files.notExists(myfilepath)) {
                    Files.createFile(myfilepath);
                    if (!Files.notExists(myfilepath)) {
                        System.out.println("Warp Config file created successfully!");
                        System.out.println(myfilepath);
                        System.out.println(myfilepath.toString());
                    }
                }

                // Send message if found
                System.out.println("Warp Config file already exists");
                System.out.println(myfilepath);
                System.out.println(myfilepath.toString());
                // Set Pathname To Support.java commands

            } catch (IOException e) {
                e.printStackTrace();
            }
            // var result = CheckFile(filename); //wrrite warp dict to file does this

            // set warp file to this path
            // warp_config_file=filepath;

            // filepath -> filename string?

            WriteWarpDictToFile();
            PrintArrayList();
            FirstRun = false;
        } else {
            WriteWarpDictToFile();
        }
    }

    public static void Reference1() {
        // test_NoStatic(); //doesn't work
        // Support instance = new Support();
    }

    public void test_NoStatic() {
        System.out.println("Running test Non Static");
    }

    public static void test_static() {
        System.out.println("Running static test");
    }

    public void Find_or_CreateFile() {
        var filename = WarpDocs.get_FilePathString();
        System.out.println("Find_or_CreateFile");
        Path file = Path.of(filename);
        try {
            // Create the empty file with default permissions, etc.
            Files.createFile(file);
            System.out.println("1");
        } catch (FileAlreadyExistsException x) {
            System.err.format("file named %s" + " already exists%n", file);
            System.out.println("1b");
        } catch (IOException x) {
            // Some other sort of failure, such as permissions.
            System.err.format("createFile error: %s%n", x);
            System.out.println("1c");
        }
    }

    public void ReadFile() {
        var filename = WarpDocs.get_FilePathString();
        System.out.println("ReadFile()");
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
                System.out.println("2");
            }
        } catch (IOException e) {
            System.out.println("Error reading file.");
        }
    }

    public void FindOrCreateFile() {
        System.out.println("WriteFile()");
        var filename = WarpDocs.get_FilePathString();
        try {
            File file = new File(filename);
            if (file.createNewFile()) {
                System.out.println("File created: " + file.getName());
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public void WriteFile() {
        var filename = WarpDocs.get_FilePathString();
        System.out.println("WriteFile()");
        try {
            FileWriter myWriter = new FileWriter(filename, true);
            myWriter.append("Files in Java might be tricky, but it is fun enough!");
            myWriter.append("\n");
            // myWriter.newLine();
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public static void DeleteLine(String filename, BufferedReader br) { // deletes line in file
    }

    public static void OverWriteLine() { // overwrites line in file with new line

    }

    public static String CheckFile() { // checks that file is in proper [] array format
        var filename = WarpDocs.get_FilePathString();

        if (CheckFileLength(filename) == 0) {
            System.out.println("File is invalid - File is empty");
            return "File is empty";
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
                String line;
                while ((line = br.readLine()) != null) {
                    // System.out.println("Checking line: " + line);
                    String result = CheckLine(line, br);
                    if (result.equals("Line is invalid")) {
                        System.out.println("Invalid line: " + line);
                        return result; // if it fails, return line.
                        // or, should I delete line and continue? i can do this by loading the entire
                        // file, and copying it to a a massive array, and omitting the bad data.
                    }
                }
            } catch (IOException e) {
                System.out.println("Error reading file 1 " + e.getMessage());
                return "Error reading file" + e.getMessage();
            }
        }

        // System.out.println("File is valid");
        var result = CheckDuplicates();
        System.out.println(result);
        return "File is valid";
    }

    public static String CheckLine(String line, BufferedReader br) {// checks that line is in proper [] array format
        try {

            // System.out.println("we reach here" + line);
            if (line.startsWith("[") && (line.endsWith("]") || line.endsWith("],") || line.endsWith("],'\n'"))) { // check
                                                                                                                  // if
                                                                                                                  // line
                                                                                                                  // starts
                                                                                                                  // with
                // [ and ends with ] or ],
                line = line.replace("[", "").replace("]", ""); // remove brackets

                String[] warp_info = line.split(","); // split by comma
                // System.out.println(Arrays.toString(warp_info));

                // check if array has less than 4 elements
                if (warp_info.length < 4) {
                    // skip array check
                    System.out.println("Invalid line, too few arguments: " + line);
                    String error = "Invalid line: " + line;
                    return error;
                } else {
                    for (int i = 0; i < warp_info.length; i++) { // check if array has less than 4 elements

                        if (i == 0) { // check if warp name isn't empty
                            String warp_name = warp_info[i].toString().replace("\"", "");
                            if (warp_name == "" || warp_name.isEmpty()) {
                                String error = "Warp name  is empty, invalid line/array " + line;
                                System.err.println(error);
                                return error;
                            }
                            // System.out.println(warp_name);
                        } else { // if it passes, make sure cords are a number
                            try { // check if warp coords are actually numbers.
                                String warp_cord = warp_info[i].toString().replace("\"", "");
                                Double.parseDouble(warp_cord); // check if cord is a number
                                // System.out.println(warp_cord);
                            } catch (NumberFormatException e) {
                                String error = "Invalid cord: " + warp_info[i];
                                System.out.println(error);
                                return error; // delete line at this point. if file is empty, it was an invalid file.
                            }
                        }

                    }
                }
                // if we reach here, most likely warp_info is good.
                LoadLineToArray(warp_info); // loads line into array, and returns array to be used in SavePos() or
                                            // whatever.

            } else {
                System.out.println("Invalid line: " + line);
                String error = "Invalid line: " + line;
                return error;
            }

        } catch (Exception e) {
            System.out.println("Error reading file.");
            String error = "Error reading file.";
            return error;
        }

        return "Line is valid";
    }

    public static String CheckFile_old(String filename) { // checks that file is in proper [] array format

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                while ((line = br.readLine()) != null) {
                    if (line.startsWith("[") && (line.endsWith("]") || line.endsWith("],"))) { // check if line starts
                                                                                               // with
                                                                                               // [ and ends with ] or
                                                                                               // ],
                        line = line.replace("[", "").replace("]", ""); // remove brackets

                        String[] warp_info = line.split(","); // split by comma
                        // System.out.println(Arrays.toString(warp_info));

                        for (int i = 0; i < warp_info.length; i++) { // check if array has less than 4 elements
                            if (i == 0) {
                                String warp_name = warp_info[i].toString().replace("\"", "");
                                System.out.println(warp_name);
                            } else {
                                try { // check if warp coords are actually numbers.
                                    String warp_cord = warp_info[i].toString().replace("\"", "");
                                    Double.parseDouble(warp_cord); // check if cord is a number
                                    // System.out.println(warp_cord);
                                } catch (NumberFormatException e) {
                                    String error = "Invalid cord: " + warp_info[i];
                                    System.out.println(error);
                                    return error; // delete line at this point. if file is empty, it was an invalid
                                                  // file.
                                }
                            }

                        }

                    } else {
                        System.out.println("Invalid line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file.");
        }
        System.out.println("File is valid");
        return "File is valid";
    }

    public static void LoadLineToArray(String[] warp_info) { // loads file into array
        var warp_dict = WarpDocs.get_Warp_Dict();
        String[] temp_Array = new String[warp_info.length];
        for (int i = 0; i < warp_info.length; i++) { // check if array has less than 4 elements
            if (i == 0) {
                String warp_name = warp_info[i].toString().replace("\"", "");
                // System.out.println(warp_name);
                temp_Array[0] = warp_name;
            } else {
                try { // check if warp coords are actually numbers.
                    String warp_cord = warp_info[i].toString().replace("\"", "");
                    Double.parseDouble(warp_cord); // check if cord is a number
                    // System.out.println(warp_cord);
                    temp_Array[i] = warp_cord;

                } catch (NumberFormatException e) {
                    String error = "Invalid cord: " + warp_info[i];
                    System.out.println(error);

                }
            }

        }

        // Collections.addAll(warp_dict, temp_Array); // add temp array to warp_dict1
        warp_dict.add(temp_Array); // add temp array to warp_dict
        WarpDocs.set_Warp_Dict(warp_dict); // send back to global variable
        // System.out.println("Loaded line into array - new warp dict: " +
        // Arrays.toString(temp_Array)); // print temp
        // array
        // String[] ok =
        // Arrays.stream(warp_dict.toArray()).map(Object::toString).toArray(String[]::new);
        // System.out.println("warp dict^^^");
        // System.out.println(Arrays.toString(warp_dict.get(warp_dict.size() - 1))); //
        // print latest added warp_dict
        // im having trouble rpint array list
    }

    public static String PrintArrayList() {// PrintsArrayList
        var warp_dict = WarpDocs.get_Warp_Dict();
        ArrayList<String> ListWarps = new ArrayList<>();

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");
            return null;

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                System.out.println(Arrays.toString(warp_dict.get(i)));
                // String[] a = warp_dict.get(i);
                ListWarps.add(Arrays.toString(warp_dict.get(i)));

            }
        }
        return ListWarps.toString();
    }

    public static String ListWarps() {// PrintsArrayList
        var warp_dict = WarpDocs.get_Warp_Dict();
        String WarpList = "";// "&6 Listing Warps!'\n";

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                String WarpName = warp_dict.get(i)[0];
                if (i == 0) {
                    WarpList += "\n" + WarpName;
                    continue;
                }
                WarpList += "\n" + WarpName;
            }
        }
        return WarpList;
    }

    public static ArrayList<String> ListWarps2() {// PrintsArrayList
        var warp_dict = WarpDocs.get_Warp_Dict();
        ArrayList<String> WarpList = new ArrayList<>();// "&6 Listing Warps!'\n";

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                String WarpName = warp_dict.get(i)[0];
                WarpList.add(WarpName);
            }
        }
        return WarpList;
    }

    public static int get_WarpPages() {
        // get total pages
        var warp_dict = WarpDocs.get_Warp_Dict();
        int WarpAmount = warp_dict.size(); // warps
        int WarpsPerPage = 5;
        int totalpages = WarpAmount / WarpsPerPage; // how many pages = amount / Warps Per Page

        // System.out.println("called get_WarpPages(); WarpAmount: "+WarpAmount+"; Total
        // Pages: "+totalpages+"; Mod: "+WarpAmount%WarpsPerPage);
        if ((WarpAmount % WarpsPerPage) > 0) {
            totalpages += 1;
            System.out.println(WarpAmount % totalpages);

        }
        return totalpages;
    }

    public static String List_Single_Warp_Page(int Page_Requested) {// PrintsArrayList //made for 5 pages of warps

        // check if WarpDict is empty
        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");
            return null;
        }

        var warp_dict = WarpDocs.get_Warp_Dict();
        ArrayList<String> WarpList = new ArrayList<>();// "&6 Listing Warps!'\n";
        String WarpList_string = "";// "&6 Listing Warps!'\n";

        int TotalPages = get_WarpPages();

        // get range of warps requested
        // e.g. page 1=warps1=5; page 2=warps 6-10; wpage 3=warps 11-15;
        // so if they want page 2; it would be warp1-5+5==5,6,7,8,9,10; page 3 would be
        // warp1-5+(5x2))->10,11,12,13,14,15 etc. etc. etc.
        // so the math is to loop for 5 warpss as usual, then multiply 5 by the pages
        // requested. if page 1 requested, , do 5x0
        int warp_selection = 0;
        for (int j = 0; j < 5; j++) { // go through 5 loops per page

            if (Page_Requested == 1 && j == 0) { // if first warp, and first page, don't add +"\n"
                warp_selection = j;
                if (warp_selection < warp_dict.size()) { // ensure we're not calling a warp that DNE in the warp dict
                    String WarpName = warp_dict.get(warp_selection)[0];
                    WarpList_string += WarpName;
                } else {
                    System.err.println("index too great: " + warp_selection);
                    break;
                }
            } else if (Page_Requested == 1) { // if first page and not first warp, then add +"\n" to the begining for
                                              // spacing
                warp_selection = j;
                if (warp_selection < warp_dict.size()) { // ensure we're not calling a warp that DNE in the warp dict
                    String WarpName = warp_dict.get(warp_selection)[0];
                    WarpList_string += "\n" + WarpName;
                } else {
                    System.err.println("index too great: " + warp_selection);
                    break; // if warp index j is greater than the warp dict size, then it mut not exist
                }
            } else if (Page_Requested != 1 && j == 0) { // if not first page...but if first warp in list, dont add +"\n"
                System.out.println("We should reach here1. Page requested:");
                System.out.println(Page_Requested);

                warp_selection = j + (5 * (Page_Requested - 1));// do the calculation. if player wants page 2; we want
                                                                // to do j[1-5] + 5*1; this gets paage requested 2;
                System.out.println(warp_selection);
                if (warp_selection < warp_dict.size()) { // ensure we're not calling a warp that DNE in the warp dict
                    String WarpName = warp_dict.get(warp_selection)[0];
                    WarpList_string += WarpName;
                } else {
                    System.err.println("index too great: " + warp_selection);
                    break;
                }
            } else if (Page_Requested != 1) { // if not first page, do the calculation
                System.out.println("We should reach here2. Page requested:");
                System.out.println(Page_Requested);

                warp_selection = j + (5 * (Page_Requested - 1));
                System.out.println(warp_selection);
                if (warp_selection < warp_dict.size()) { // ensure we're not calling a warp that DNE in the warp dict
                    String WarpName = warp_dict.get(warp_selection)[0];
                    WarpList_string += "\n" + WarpName;
                } else {
                    System.err.println("index too great: " + warp_selection);
                    break;
                }
            }
        }

        // next todo
        // test out if this prints 5 warps at a time and breaks if the index is greater
        // than warp_dict.size()
        System.out.println("Here is your WarpList String. Printing...");
        System.out.println(WarpList_string);

        return WarpList_string;
    }

    public static ArrayList<String> ListWarpPages(int Page_Requested) {// PrintsArrayList //made for 5 pages of warps

        // check if WarpDict is empty
        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");
            return null;
        }

        var warp_dict = WarpDocs.get_Warp_Dict();
        ArrayList<String> WarpList = new ArrayList<>();// "&6 Listing Warps!'\n";
        String WarpList_string = "";// "&6 Listing Warps!'\n";

        int TotalPages = get_WarpPages();

        // TODO: Fix this code later

        // System.out.println("Printing ArrayList");
        // for(int i=0; i<totalpages;i++){ //for each page
        // for (int j = 0; j < WarpsPerPage; j++) { //go through 5 loops per page
        // if(j<warp_dict.size()){ //ensure we're not calling a warp that DNE in the
        // warp dict
        // String WarpName=warp_dict.get(i)[0];
        // WarpList.add(WarpName);
        // }
        // }
        // }

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                String WarpName = warp_dict.get(i)[0];
                WarpList.add(WarpName);
            }
        }
        return WarpList;
    }

    public static ArrayList<String> getWarpDict() {// PrintsArrayList
        var warp_dict = WarpDocs.get_Warp_Dict();
        ArrayList<String> WarpList = new ArrayList<String>();

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                String WarpName = warp_dict.get(i)[0];
                WarpList.add(WarpName);
            }
        }
        return WarpList;
    }

    public static String Warp_info() {// PrintsArrayList
        var warp_dict = WarpDocs.get_Warp_Dict();
        String WarpList = "§6Listing Warps!\n=========";

        if (Warp_Dict_isEmpty()) {
            System.out.println("WarpDict is Empty");

        } else {
            System.out.println("Printing ArrayList");
            for (int i = 0; i < warp_dict.size(); i++) {
                String WarpName = warp_dict.get(i)[4]; // this is not setup yet; but im thinking it will have who
                                                       // created it and when.
                WarpList += "\n§a" + WarpName;
            }
        }
        return WarpList;
    }

    public void Vec3toArray(String[] vec, String warpname) { // takes in Vec 3, puts it to an array format to save
                                                             // warp... needs to pass name as well.
        // Double[] TempArray = {vex.getX, vec.getY, vec.getZ};
        // String[] new_warp = ["warpname"]+TempArray;

        // calls SetWarp next to save warp??
        // setwarp(new_warp);
        // return result to mc?
    }

    //

    public Double[] ArrayToVec3(String[] warp_cords) { // takes in warp cords and dishes out vec 3 from warp. Typically
                                                       // will be used for a getwarp.

        // Vec3 outputwarp;
        // outputwarp.x = warp[1];
        // outputwarp.y = warp[2];
        // outputwarp.z = warp[3];
        return null;
    }

    public void GetArrayCoordinates(String arrayname) {

        // System.err.println(result);
    }

    public Double[] ReturnWarpCords(int Warp_Dict_Index) {
        var warp_dict = WarpDocs.get_Warp_Dict();
        // int index = instance.findWarpIndex("abc");

        // String[] warpchoice = warp_dict.get(Warp_Index);
        Double[] cords = ReturnArrayCords(warp_dict.get(Warp_Dict_Index));

        return cords;
    }

    public static Double[] FindWarpCords(String warpname) { // finds them if in the warp dict already
        var warp_dict = WarpDocs.get_Warp_Dict();
        // var filename=WarpDocs.get_FilePathString();

        if (Warp_Dict_isEmpty() && File_isEmpty()) {
            System.err.println("Error, there are no warps in file/Dict! Error " + 7712); // code 7712 means nothing is
                                                                                         // there
            return null; // code meaning no warps in file.
        }
        System.out.println("Finding Warp Cords For: " + warpname);

        int index = findWarpIndex(warpname);

        if (index == 77712) { // code 7712 meaning couldnt find index of warps; nothing is there
            System.err.println("Error finding warp, code index: " + index);
            return null;
        }

        Double[] cords = ReturnArrayCords(warp_dict.get(index));
        System.out.println("Found Warp Cords For: " + warpname + " - " + Arrays.toString(cords));
        return cords;
    }

    public static int findWarpIndex(String warpname) { // returns int of indesx
        var warp_dict = WarpDocs.get_Warp_Dict();

        // warp_dict.indexOf("String");
        for (int i = 0; i < warp_dict.size(); i++) {
            // System.out.println("we reach here2 ");
            String[] a = warp_dict.get(i);

            if (a[0].contains(warpname)) {
                // System.out.println("SUCESSFUL - found " + warpname);
                return i;
            }
        }
        System.out.println("did not find index for: " + warpname);
        return 77712; // my failure code
    }

    public static Double[] ReturnArrayCords(String[] array) { // eventually return Array Cords as Vec3

        Double x = Double.parseDouble(array[1]);
        Double y = Double.parseDouble(array[2]);
        Double z = Double.parseDouble(array[3]);

        Double[] Warp_cords = { x, y, z };
        System.out.println(Arrays.toString(Warp_cords));
        // Eventually, Vec3 warp_cords.x = "" "" "" and return Vec3 Warp_Cords
        return Warp_cords;
    }

    public static ArrayList<String> CheckDuplicates() { // checks for duplicate warp names, appends (1) to it if it
                                                        // finds one and returns true;
        var warp_dict = WarpDocs.get_Warp_Dict();
        System.out.println("Checking for duplicates in array");

        ArrayList<String> duplicate_names = new ArrayList<String>();
        boolean duplicates = false;

        // outerLoop: // loop label
        for (int i = 0; i < warp_dict.size(); i++) {
            // System.out.println(i);
            String warp_name = warp_dict.get(i)[0];
            // System.out.println(Integer.parseInt(warp_name, 16));
            for (int j = 0 + 1; j < warp_dict.size(); j++) {
                // System.out.println(j);

                // if(i==j){
                // System.out.println("skipping as: "+i+ " = "+j);
                // continue outerLoop;
                // }
                String comparing_warp_name = warp_dict.get(j)[0];
                // System.out.println(Integer.parseInt(comparing_warp_name, 16));

                // making sure indices are not refering to themself, and two separate warps are
                // equal
                if (warp_name.equals(comparing_warp_name) && i != j) {// can also replace this with isDuplicate()
                                                                      // methopd. already written for strings, produces
                                                                      // same result// &&
                                                                      // warp_dict.get(i)[1]!=warp_dict.get(j)[1]) {
                                                                      // //making sure
                    // the inicies are not the referring the same object
                    // System.out.println("values are equal:" + warp_name + " & " +
                    // comparing_warp_name);
                    // if (warp_dict.indexOf(warp_dict.get(i)) ==
                    // warp_dict.indexOf(warp_dict.get(j))) { //check if indices are the same
                    // //System.out.println(true);

                    // continue;
                    // }

                    duplicates = true;

                    String[] TempWarp = warp_dict.get(j);
                    TempWarp[0] = TempWarp[0] + "_1"; // Appends (1) to duplicate name.

                    if (duplicate_names.contains(TempWarp[0])) {
                        TempWarp[0] = TempWarp[0] + "_1"; // appends an extra 1 to warp name
                    }
                    warp_dict.set(j, TempWarp);

                    // adds duplicates to array for list later.
                    duplicate_names.add(warp_name);
                    duplicate_names.add(TempWarp[0]);

                    // allows program to continue in case there are any other duplicates
                }
            }
        }

        // save to warp dict
        WarpDocs.set_Warp_Dict(warp_dict);

        if (duplicates) {
            System.out.println("Successfully checked for duplicates and updated file");
            System.out.println(duplicate_names.toString());
            return duplicate_names;
        } else if (duplicate_names.isEmpty()) {
            System.out.println("No duplicates found");
            return null;
        } else {
            System.err.println("Error, duplicate names is not empty yet no duplicates have been reported: ");
            System.err.println(duplicate_names.toString());
            return null;
        }

        // if it finds a duplicate, return true; it will then prompt you to remove a
        // warp.
        // if file_check is true, then it will check the file for duplicates, it wil
        // re-write the second warp name and append "(1)"; then save to file

    }

    public boolean isDuplicate(String a, String b, int ind_a, int ind_b) {

        if (a.equals(b) && ind_a != ind_b) {
            System.out.println("match found");
            return true;
        } else if (a == b) {
            System.err.println("incorrect match founnd");
            return true;
        } else {
            System.out.println("no ma tch found");
            return false;
        }
    }

    public boolean old_SetWarp(String[] warp_array) {
        var warp_dict = WarpDocs.get_Warp_Dict();
        System.out.println("Attempting to add warp: " + warp_array[0]);

        // check array if its correct format
        if (checkArray(warp_array)) {

            // check if warp already exists
            if (FindWarpCords(warp_array[0]) != null) { // if FindWarpCords isn't null; meaning it pulls a result
                System.err.println("Warp " + warp_array[0] + " Already Exists!");
                return false;
            }
        }

        // if warp format is valid and not a duplicate, add warp to dict
        System.out.println("Adding warp " + warp_array[0] + " ...");
        warp_dict.add(warp_array);
        WarpDocs.set_Warp_Dict(warp_dict); // save warp dict
        // check if warp was added to dict
        if (FindWarpCords(warp_array[0]) != null) { // if FindWarpCords does not pull up null entry; meaning it is in
                                                    // dict
            System.out.println("Successfully added warp: " + warp_array[0]);
            WriteWarpDictToFile();
            return true;
        }

        // if we reach here, warp not added
        System.err.println(
                "Error, attempted to add warp: " + warp_array[0] + " But warp was not found in Dict. Error code 77712");
        return false;
    }

    public boolean checkArray(String[] name) {
        // check if array is correct length
        if (name.length != 4) {
            System.err.println(
                    "Invalid array length. Array length is " + name.length + " contains:" + Arrays.toString(name));
            return false;
            // return false, not valid array length
        }

        // Double[] temp
        if ((name[0] != "") && !name[0].isEmpty()) { // check if name is not empty

            // check if cords are valid
            int i = 1;
            while (i < name.length - 1) {
                try { // check if warp cords are actually numbers.
                    String warp_cord = name[i].toString().replace("\"", "");
                    Double.parseDouble(warp_cord); // check if cord is a number
                    // System.out.println(warp_cord);
                    // temp_Array[i] = warp_cord;

                } catch (NumberFormatException e) {
                    String error = "Invalid cord: " + name[i];
                    System.out.println(error);
                    return false;

                }
                i++;// incriment string by 1
            }
        }
        // if we reach this far, array is good.
        return true;
    }

    public static boolean DeleteWarp(String warp_name) { // deletes warp, saves to file
        var warp_dict = WarpDocs.get_Warp_Dict();
        System.out.println("Attempting To Delete Warp: " + warp_name + "...");

        int index = findWarpIndex(warp_name);
        if (index == 77712 || index == 77713) {
            System.err.println("Error, unable to find warp: " + warp_name + " In Warp Delete. Error code: " + index);

            return false;
        }
        warp_dict.remove(index);
        WarpDocs.set_Warp_Dict(warp_dict);

        if (FindWarpCords(warp_name) == null) {
            System.out.println("Warp Successfully Deleted");
            WriteWarpDictToFile();
            return true;
        } else {
            System.err.println(
                    "Still found warp in Dict after Attempted removal of warp: " + warp_name + "error code 77713"); // code
                                                                                                                    // 7713
                                                                                                                    // means
                                                                                                                    // something
                                                                                                                    // is
                                                                                                                    // there
                                                                                                                    // that
                                                                                                                    // shouldnt
                                                                                                                    // be

            return false; // unsuccessful, warp still there for some reason?
        }
        // Find Warp in warp_dict.getIndexOf("WarpName") and delete
        // warp.dict.get(index); then save to file
    }

    public String[] LoadWarp(String warp_name) {
        // Find Warp in warp_dict.getIndexOf("WarpName") and return
        // warp.dict.get(index); then have temp = the return, so i can do temp[1][2][3]
        // to get coordinates for warp or Array.toString(warp_dict.get(index));
        return null;
    }

    public void ArrayListToFile() {
        // write warp_dict to file
    }

    public static String setWarp(String WarpName, String[] Cords) {
        System.out.println("Saving Pos");

        var warp_dict = WarpDocs.get_Warp_Dict();
        String[] Warp = { WarpName, Cords[0], Cords[1], Cords[2] };

        System.out.println("printing passedd warp array\n " + Arrays.toString(Warp));
        warp_dict.add(Warp);
        WarpDocs.set_Warp_Dict(warp_dict);
        WriteWarpDictToFile();

        var warpIndex = findWarpIndex(WarpName);

        if (warpIndex != 77712 && warpIndex >= 0) {
            System.out.println("Successfully Saved Pos");
            System.out.println(warpIndex);

            // Check for Duplicates
            ArrayList<String> results = CheckDuplicates();
            if (results != null) {
                // System.out.println("printing rsults");
                // System.out.println(results.getLast());
                return results.getLast(); // send new warp name
            }

            return "true";// we send string boolean so we can return whatever results naming convention we
                          // would like from CheckDuplicates
        } else {
            System.out.println("Could Not Saved Pos");
            return "false";
        }
    }

    public static void SavePos(String PosName, String Cords) { // Eventually Cords will be of type Vec3
        var filename = get_FilePathString();
        var warp_dict = WarpDocs.get_Warp_Dict();

        System.out.println("Saving Pos");

        String[] Warp = { PosName, Cords };
        // String[] Warp = {PosName, Cords.getX(), Cords.getY(), Cords.getZ()};
        // //Eventually Cords will be of type Vec3

        try {
            // FileWriter myWriter = new FileWriter(filename, true); //try writing to file,
            // append set to true
            RandomAccessFile myWriter = new RandomAccessFile(filename, "rw");
            File file = new File(filename);
            // Check File
            // CheckDuplicates(Warp[0]); //checks for duplicates with Pos Name;

            // if (CheckDuplicates(Warp[0]) == true) {
            // System.out.println("Duplicate Pos Name Found, Overwriting Pos");
            // OverWriteLine();
            // } else {
            // myWriter.seek(0); //seek to beginning of file

            SeekFileEnd(filename, myWriter); // seek to end of file
            SeekBlankLine(filename, myWriter, file); // seek to end of file and add blank line if needed

            myWriter.writeBytes(Arrays.toString(Warp));
            myWriter.close();

            System.out.println("Successfully wrote to the file.");

            warp_dict.add(Warp);
            WarpDocs.set_Warp_Dict(warp_dict);
            WriteWarpDictToFile();
            // check for if this worked
            // findWarpPos

        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public static RandomAccessFile SeekFileEnd(String filename, RandomAccessFile myWriter) {
        try {
            myWriter.seek(myWriter.length());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    public static boolean SeekBlankLine(String filename, RandomAccessFile myWriter, File file) {
        try {
            myWriter.seek(file.length()); // seek end of file
            int lastChar = myWriter.read(); // read last char
            if (lastChar != '\n') { // check if last char is not a newline //&& lastChar != '\r') - //not escape
                                    // char?
                myWriter.write('\n'); // write a newline if not present
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return true;
    }

    public static long CheckFileLength(String filename) {
        try {
            RandomAccessFile raf = new RandomAccessFile(filename, "r");
            long fileLength = raf.length();
            raf.close();
            // System.out.println(fileLength);
            return fileLength;
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println(e);
        }

        return 0;
    }

    public static boolean File_isEmpty() {
        var filename = WarpDocs.get_FilePathString();
        try {
            RandomAccessFile raf = new RandomAccessFile(filename, "r");
            long fileLength = raf.length();
            raf.close();

            if (fileLength == 0) {
                return true;
            } else if (fileLength < 9) {
                System.out.println("file is not empty, but may be too short");
                return false;
            } else {
                return false;
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println(e);
            return false; // false because error means something is there??
        }
    }

    public static boolean Warp_Dict_isEmpty() {
        var warp_dict = WarpDocs.get_Warp_Dict();

        if (warp_dict.size() == 0) {
            return true;
        }
        return false;
    }

    public static boolean WriteWarpDictToFile() {
        var warp_dict = WarpDocs.get_Warp_Dict();

        // check if dict is empty
        if (warp_dict.size() == 0) { // check if dict is empty. try to fill if it is.
            String result = CheckFile();
            System.out.println(result);
            // abort
            if (warp_dict.size() == 0) {
                System.out.println("Dict is empty. Please check file to ensure no data is erased!");

                if (File_isEmpty()) {
                    System.out.println("File is empty. Please check file to ensure no data is erased!");
                    System.out.println("File and warpdict is empty.");
                    return true;
                }
                System.err.println(
                        "Warp dict is empty, but file is not empty (may be too shot of file). Please check file.");
                return false;
            }
        }

        // System.out.println("Warp dict is not empty. It is: "+warp_dict.size());
        // System.out.println("File not empty? File size is: "+CheckFileLength(filename)
        // );
        // if dict not empty, write dict to file. first, save old file.
        WriteWarps();
        // WriteFile2(filename, null);
        return true;
    }

    public static void WriteWarps() {
        var warp_dict = WarpDocs.get_Warp_Dict();
        var filename = WarpDocs.get_FilePathString();

        System.out.println("Writing Warps To File: " + filename);
        try {
            FileWriter myWriter = new FileWriter(filename, false);

            for (int i = 0; i < warp_dict.size(); i++) {
                myWriter.append(Arrays.toString(warp_dict.get(i)).replace(" ", ""));
                myWriter.append("\n");
            }
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public void WriteFile2(String[] single_warp_array) {
        var warp_dict = WarpDocs.get_Warp_Dict();
        var filename = WarpDocs.get_FilePathString();
        System.out.println("WriteFile()");
        try {
            FileWriter myWriter = new FileWriter(filename, false);
            myWriter.write(Arrays.deepToString(warp_dict.toArray())); // not warp_dict.toString()
            myWriter.append("\n");
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

}
