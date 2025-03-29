package task1;

import java.util.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class TaskOne {
    
    // store all the output in this ArrayList for testing purposes
    private static final List<String> bufferOutput = new ArrayList<>();
    
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            TaskOne taskA = new TaskOne();
            
            System.out.println("Enter commands: cat, sort, uniq, wc or | ");
            while (true) {
                System.out.print(">> ");
                String input = scanner.nextLine().trim();
                try {
                    taskA.executeCommands(input);
                    bufferOutput.forEach(System.out::println);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                } finally {
                    bufferOutput.clear();
                }
            }
        }
    }
    // To be completed
    public void executeCommands(String inputString) {
        if (inputString == null || inputString.trim().isEmpty()) {
            return;
        }

        String[] commands = inputString.split("\\|");
        List<String> intermediateOutput = null;
        for (String command : commands) {
            command = command.trim();
            String[] parts = command.split(" ");
            String cmd = parts[0];
            String fileName = null;
            boolean countLinesOnly = false;
            
            if (cmd.equals("wc") && parts.length > 1) {
            	if (parts[1].equals("-l")) {
            		countLinesOnly = true;
            		fileName = parts.length > 2 ? parts[2] : null;
            	} else {
            		fileName = parts[1];
            	}
            } else {
            	fileName = parts.length > 1 ? parts[1] : null;
            }

            if (intermediateOutput == null) {
                if (fileName == null) {
                    throw new IllegalArgumentException("Missing filename for " + cmd);
                }
                intermediateOutput = cat(fileName);
            }
            
            switch (cmd) {
                case "cat":
                    if (fileName == null) throw new IllegalArgumentException("Missing filename for cat");
                    intermediateOutput = cat(fileName);
                    break;
                case "sort":
                    intermediateOutput = sort(intermediateOutput);
                    break;
                case "uniq":
                    intermediateOutput = uniq(intermediateOutput);
                    break;
                case "wc":
                    bufferOutput.clear();
                    bufferOutput.add(wc(intermediateOutput, countLinesOnly));
                    return;
                default:
                    throw new IllegalArgumentException("Invalid command " + cmd);
            }   
        }
        if (intermediateOutput != null) {
            bufferOutput.addAll(intermediateOutput);
        }
    }

    private List<String> cat(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) throw new IllegalArgumentException("Invalid file " + filePath);
        if (file.isDirectory()) throw new IllegalArgumentException(filePath + " is a directory");
        
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read file " + filePath);
        }
        return lines;
    }

    private String wc(List<String> lines, boolean countLinesOnly) {
        int numLines = lines.size();
        int numWords = 0;
        int numChars = 0;

        for (String line : lines) {
            numChars += line.length();
            numWords += line.isEmpty() ? 0 : line.split("\\s+").length;
        }

        if (countLinesOnly) {
            return String.valueOf(numLines);
        } else {
            return numLines + " " + numWords + " " + numChars;
        }
    }
    
    private List<String> sort(List<String> lines) {
        if (lines == null) throw new IllegalArgumentException("No input for sort");
        List<String> sortedLines = new ArrayList<>(lines);
        Collections.sort(sortedLines);
        return sortedLines;
    }
    
    private List<String> uniq(List<String> lines) {
        List<String> result = new ArrayList<>();
        String previous = null;
        for (String line : lines) {
            if (!line.equals(previous)) {
                result.add(line);
            }
            previous = line;
        }
        return result;
    }

    public List<String> getCommandOutput() {
        return new ArrayList<>(bufferOutput);
    }
}
