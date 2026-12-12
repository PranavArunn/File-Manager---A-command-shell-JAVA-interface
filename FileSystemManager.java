

import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.text.SimpleDateFormat;
import java.util.Date;


public class FileSystemManager {

    private File currentDirectory;

    private Scanner scanner;

    private SimpleDateFormat dateFormat;


    public FileSystemManager() {

        currentDirectory = new File(System.getProperty("user.dir"));
        scanner = new Scanner(System.in);
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    public void start() {
        System.out.println("Welcome to the File System Manager!");
        System.out.println("Type 'help' to see available commands.");

        boolean running = true;
        while (running) {
            System.out.print(currentDirectory.getAbsolutePath() + "> ");
            String command = scanner.nextLine().trim();
            if(command.isEmpty()){
                continue;
            }

            running = processCommand(command);
        }
        scanner.close();
        System.out.println("GoodBye!");

    }

    private boolean processCommand(String command) {
        String[] parts = command.trim().split("\\s+", 2);
        String commandName = parts[0].toLowerCase();
        String args = (parts.length > 1) ? parts[1] : "";

        switch (commandName) {
            case "help":
                displayHelp();
                break;
            case "ls":
                listFiles();
                break;
            case "cd":
                changeDirectory(args);
                break;
            case "pwd":
                System.out.println(currentDirectory.getAbsolutePath());
                break;
            case "mkdir":
                createDirectory(args);
                break;
            case "touch":
                createFile(args);
                break;
            case "rm":
                delete(args);
                break;
            case "rename":
                String[] names = args.split("\\s+");
                if(names.length != 2){
                    System.out.println("Usage: rename <old> <new>");
                }
                else{
                    rename(names[0], names[1]);
                }
                break;
            case "find":
                findFiles(args);
                break;
            case "info":
                displayFileInfo(args);
                break;
            case "exit":
                return false;
            default:
                System.out.println("Unknown command. Type 'help' for available commands.");
        }

        return true;
    }

    private void displayHelp() {
        System.out.println("\nAvailable commands:");
        System.out.println("  help              - Display this help message");
        System.out.println("  ls                - List files in current directory");
        System.out.println("  cd <directory>    - Change to specified directory (use .. for parent)");
        System.out.println("  pwd               - Print current directory path");
        System.out.println("  mkdir <name>      - Create a new directory");
        System.out.println("  touch <name>      - Create a new file");
        System.out.println("  rm <name>         - Delete a file or directory");
        System.out.println("  rename <old> <new> - Rename a file or directory");
        System.out.println("  find <pattern>    - Search for files matching pattern");
        System.out.println("  info <name>       - Display file information");
        System.out.println("  exit              - Exit the program");
    }

    private void listFiles() {
        File[] files  = currentDirectory.listFiles();
        if(files == null){
            System.out.println("cannot return this directory");
            return;
        }
        if(files.length == 0){
            System.out.println("Empty directory");
            return;
        }

        for (File file : files){
            String type = file.isFile() ? "-" : "d";
            System.out.println(type + " " + file.getName());
        }

    }

    private void changeDirectory(String dirName) {
        if(dirName.isEmpty()){
            System.out.println("Usage: cd <directory>");
            return;
        }
        if(dirName.equals("..")){
            File parent = currentDirectory.getParentFile();
            if(parent == null){
                System.out.println("Already at top directory");
            }else{
                currentDirectory = parent;
            }
            return;
        }

        File target = new File(currentDirectory, dirName);
        if(target.isDirectory()){
            currentDirectory = target.toPath().normalize().toFile();
        }
        else{
            System.out.println("Directory not found: " + dirName);
        }
    }

    private void createDirectory(String dirName) {
        if (dirName.isEmpty()) {
            System.out.println("Usage: mkdir <name>");
            return;
        }
        File dir = new File(currentDirectory, dirName);
        if(dir.exists()){
            System.out.println("Already exists : -" + dirName);
        }
        else if(dir.mkdir()){
            System.out.println("Directory created: -" + dirName);
        }
        else{
            System.out.println("Could not create directory: " + dirName);
        }
    }

    private void createFile(String fileName) {
        if(fileName.isEmpty()){
            System.out.println("Usage: touch <name>");
            return;
        }
        File file = new File(currentDirectory, fileName);
        try{
            if(file.createNewFile()){
                System.out.println("File created: " + fileName);
            }
            else{
                System.out.println("Already exists: " + fileName);
            }
        } catch (IOException e){
            System.out.println("Could not create file: " + e.getMessage());
        }
    }

    private void delete(String name) {
        if (name.isEmpty()) {
            System.out.println("Usage: rm <name>");
            return;
        }

        File target = new File(currentDirectory, name);
        if(!target.exists()){
            System.out.println("Not found: " + name);
            return;
        }

        if(currentDirectory.toPath().normalize().startsWith(target.toPath().normalize())){
            System.out.println("Cannot delete the current or the parent directory");
            return;
        }
        if(target.isDirectory()){
            System.out.println("Delete folder '" + name + "' and everything in it (y/n)");
            if(!scanner.nextLine().trim().equalsIgnoreCase("y")){
                System.out.println("Cancelled");
                return;
            }
        }

        if(deleteRecursively(target)){
            System.out.println("Deleted: " + name);
        }
        else{
            System.out.println("Could not delete: " + name);
        }

    }

    private boolean deleteRecursively(File file){
        if(file.isDirectory() && !java.nio.file.Files.isSymbolicLink(file.toPath())) {
            File[] children = file.listFiles();
            if(children != null){
                for(File child : children){
                    deleteRecursively(child);
                }
            }
        }
        return file.delete();
    }

    private void rename(String oldName, String newName) {
        File oldFile = new File(currentDirectory, oldName);
        File newFile = new File(currentDirectory, newName);

        if(!oldFile.exists()){
            System.out.println("Not found: " + oldName);
        }
        else if(newFile.exists()){
            System.out.println("Already exists: " + newName);
        }
        else if(oldFile.renameTo(newFile)){
            System.out.println("Renamed " + oldName + " to " + newName);
        }
        else{
            System.out.println("Could not rename: " + oldName);
        }
    }

    private void findFiles(String pattern) {
        if(pattern.isEmpty()){
            System.out.println("Usage: find <pattern>");
            return;
        }
        int found = searchDirectory(currentDirectory, pattern.toLowerCase());
        System.out.println(found + " match(es) found");
    }

    private int searchDirectory(File folder, String pattern){
        File[] files = folder.listFiles();
        if(files == null){
            return 0;
        }
        int count = 0;
        for(File file: files){
            if(file.getName().toLowerCase().contains(pattern)){
                System.out.println(file.getAbsolutePath());
                count++;
            }

            if(file.isDirectory() && !java.nio.file.Files.isSymbolicLink(file.toPath())){
                count+=searchDirectory(file, pattern);
            }
        }
        return count;
    }

    private void displayFileInfo(String fileName) {
        if(fileName.isEmpty()){
            System.out.println("Usage: info <name>");
            return;
        }
        File file = new File(currentDirectory, fileName);
        if(!file.exists()){
            System.out.println("Not found: " + fileName);
            return;
        }
        System.out.println("Name:          " + file.getName());
        System.out.println("Path:          " + file.getAbsolutePath());
        System.out.println("Type:          " + (file.isDirectory() ? "Directory" : "File"));

        if (file.isFile()) {
            System.out.println("Size:          " + file.length() + " bytes");
        }
        System.out.println("Last modified: " + dateFormat.format(new Date(file.lastModified())));
        System.out.println("Readable:      " + file.canRead());
        System.out.println("Writable:      " + file.canWrite());
        System.out.println("Hidden:        " + file.isHidden());
    }

    public static void main(String[] args) {
        FileSystemManager manager = new FileSystemManager();
        manager.start();
    }
}