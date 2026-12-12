# Command Shell Interface

A command-line file management system written in Java. It works like a simple shell: you type commands to browse, create, rename, search and delete files.

## Features

- Browse folders and see where you are
- Create files and folders
- Delete files and folders, with confirmation before removing a folder
- Rename files and folders
- Search by name through all subfolders
- View file details such as size, last modified time and permissions

## Requirements

Java Development Kit (JDK) 8 or later.

## How to run

```bash
javac FileSystemManager.java
java FileSystemManager
```

The program starts in the folder you run it from.

## Commands

| Command | Description |
|---|---|
| `help` | Show all commands |
| `ls` | List files (`-`) and folders (`d`) |
| `cd <directory>` | Change folder (`cd ..` goes up) |
| `pwd` | Print the current folder path |
| `mkdir <name>` | Create a folder |
| `touch <name>` | Create an empty file |
| `rm <name>` | Delete a file or folder |
| `rename <old> <new>` | Rename a file or folder |
| `find <pattern>` | Search for names containing the pattern |
| `info <name>` | Show file or folder details |
| `exit` | Quit the program |

## Example session

The paths below are examples.

```
/home/user/project> mkdir test
Directory created: -test
/home/user/project> cd test
/home/user/project/test> touch notes.txt
File created: notes.txt
/home/user/project/test> ls
- notes.txt
/home/user/project/test> find note
/home/user/project/test/notes.txt
1 match(es) found
/home/user/project/test> exit
GoodBye!
```

## Concepts used

`java.io.File`, recursion, exception handling, `Scanner` input, `switch` statements, string splitting and `SimpleDateFormat`.

## Limitations

- `rm` deletes permanently. Files do not go to the Recycle Bin or Trash.
- `rename` does not support names containing spaces.
- `find` matches part of a name and does not support wildcards such as `*`.

## Author

Made by Pranav Arun
