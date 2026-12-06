import Output.DirectoryFormatter;
import Serializer.JsonSerializer;
import com.google.gson.JsonObject;

public Scanner sc = new Scanner(System.in);
public DirectoryFormatter dirForm = new DirectoryFormatter();

void main() throws IOException {
    dirForm.createScansDir();
    app();
}

public void app() throws IOException {
    int index;
    do{
        IO.println("""
                1.\tCreate Record
                2.\tView Existing
                
                0.\tExit
                """);
        index = sc.nextInt();
        sc.nextLine();
        switch(index) {
            case 1 :
            {
                initDataScrape();
                break;
            }
            case 2 :
            {
                Path scansDir = dirForm.getScansDir();
                List<Path> records = listRecordFolders(scansDir);

                if (records.isEmpty()) {
                    IO.println("No saved records.");
                    break;
                }

                for (int i = 0; i < records.size(); i++) {
                    IO.println((i + 1) + ". " + records.get(i).getFileName());
                }

                IO.println("Choose a record number:");
                int choice = sc.nextInt();
                sc.nextLine();

                if (choice < 1 || choice > records.size()) {
                    IO.println("Invalid option.");
                    break;
                }

                getInfo(records.get(choice - 1));
            }
            case 0 :
            {
                IO.println("bye!");
                break;
            }
            default :
            {
                IO.println("Invalid Option");
                break;
            }
        }
        }while(index != 0);
}
public void initDataScrape() throws IOException {
    IO.println("Enter Path: "); // /Users/setu20117306/Desktop/testicals
    String path = sc.nextLine();
    FileReader.readTextFiles(path);
}
public void getInfo(Path resultsDir) throws IOException {
    IO.println("Enter a key word you want to find: ");
    String value = sc.nextLine().trim();
    JsonSerializer serializer = new JsonSerializer();
    List<JsonObject> results = serializer.readJSONtoArray(resultsDir, value);
    printResults(results);


}

private List<Path> listRecordFolders(Path scansDir) throws IOException {
    try (var paths = Files.list(scansDir)) {
        return paths
                .filter(Files::isDirectory)
                .sorted()
                .toList();
    }
}
public void printResults(List<JsonObject> results)
{
    if (results.isEmpty()) {
        System.out.println("Couldn't Find similarities");
        return;
    }

    for (JsonObject result : results) {
        JsonObject text = result.getAsJsonObject("text");
        JsonObject file = result.getAsJsonObject("file");

        System.out.println("File Found:");
        System.out.println("  Name:\t" + file.get("filename").getAsString());
        System.out.println("  Extension:\t" + file.get("extension").getAsString());
        System.out.println("  Path:\t" + file.get("path").getAsString());
        System.out.println("  Size:\t" + file.get("fileSize").getAsLong() + " Bytes");
        System.out.println("  Hash:\t" + file.get("fileHash").getAsString());
        System.out.println("  Method:\t" + text.get("extractionMethod").getAsString());
        System.out.println("  Text Found:\t");

        String extractedText = text.get("extractedTxt").getAsString();
        System.out.println("  " + extractedText.replace("\n", "\n  "));

        System.out.println("----------------------------------------");
    }
}


