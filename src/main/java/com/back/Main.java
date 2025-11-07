package com.back;

import java.io.*;
import java.sql.ClientInfoStatus;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    static final String DB_DIR = "db";
    static final String WISE_SAYING_DIR = DB_DIR + "/wiseSaying";
    static final String LAST_ID_FILE = WISE_SAYING_DIR + "/lastId.txt";
    static final String DATA_JSON_FILE = WISE_SAYING_DIR + "/data.json";

    private static void createDatabaseDirs() {
        File dbDir = new File(DB_DIR);
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
    }

    private static int loadLastId() {
        File file = new File(LAST_ID_FILE);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine();
            if (line != null && !line.trim().isEmpty()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("lastId.txt 파일을 읽거나 파싱하는 중 오류 발생: " + e.getMessage());
        }
        return 0;
    }

    private static void saveLastId(int id) {
        File file = new File(LAST_ID_FILE);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(String.valueOf(id));
        } catch (IOException e) {
            System.err.println("lastId.txt 파일을 저장하는 중 오류 발생");
        }
    }

    private static void saveWiseSayingToFile(WiseSaying wiseSaying) {
        File file = new File(WISE_SAYING_DIR + "/" + wiseSaying.id + ".json");
        try (FileWriter fileWriter = new FileWriter(file)) {
            wiseSaying.jsonObject().writeJSONString(fileWriter);
        } catch (IOException e) {
            System.err.println(wiseSaying.id + "json 파일을 저장하는 중 오류 발생" + e.getMessage());
        }
    }

    private static WiseSaying loadWiseSayingFromFile(int id) {
        File file = new File(WISE_SAYING_DIR + "/" + id + ".json");
        if (!file.exists()) {
            return null;
        }
        try (FileReader reader = new FileReader(file)) {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(reader);
            return WiseSaying.fromJsonObject(jsonObject);
        } catch (IOException | ParseException e) {
            System.err.println(id + "json 파일을 읽거나 파싱하는 중 오류 발생");
            return null;
        }
    }


    private static void deleteWiseSayingFile(int id) {
        File file = new File(WISE_SAYING_DIR + "/" + id + ".json");
        if (file.exists()) {
            if (!file.delete()) {
                System.err.println(id + "json 파일 삭제 실패");
            }
        }
    }

    private static void buildDataJson(WiseSaying[] wiseSayings, int wiseSayingsLastIndex) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[");
        jsonBuilder.append("\n");

        boolean first = true;

        for (int i = 0; i <= wiseSayingsLastIndex; i++) {
            if (wiseSayings[i] != null) {
                if (!first) {
                    jsonBuilder.append("\n");
                }
                String jsonObjectString = wiseSayings[i].jsonObject().toJSONString();
                jsonBuilder.append(jsonObjectString);
                first = false;
            }
        }
        jsonBuilder.append("\n]");


        File dataFile = new File(DATA_JSON_FILE);
        try (FileWriter fileWriter = new FileWriter(dataFile)) {
            fileWriter.write(jsonBuilder.toString());
        } catch (IOException e) {
            System.err.println("data.json 파일 저장 중 오류 발생");
        }


    }


    public static void main(String[] args) {


        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.


        while (true) {
            System.out.println("== 명언 앱 ==");

            Scanner scanner = new Scanner(System.in);

            createDatabaseDirs();
            int lastId = loadLastId();
            WiseSaying[] wiseSayings = new WiseSaying[100];
            int wiseSayingsLastIndex = -1;

            for (int i = 1; i <= lastId; i++) {
                WiseSaying loadedWiseSaying = loadWiseSayingFromFile(i);
                if (loadedWiseSaying != null) {
                    if (loadedWiseSaying.id - 1 < wiseSayings.length) {
                        wiseSayings[loadedWiseSaying.id - 1] = loadedWiseSaying;
                        if (loadedWiseSaying.id - 1 > wiseSayingsLastIndex) {
                            wiseSayingsLastIndex = loadedWiseSaying.id - 1;
                        }
                    }
                }
            }

            while (true) {

                System.out.print("명령) ");
                String cmd = scanner.nextLine().trim();

                if (cmd.equals("종료")) {
                    System.out.println(" ");
                    System.out.println("프로그램 다시 시작..");
                    System.out.println(" ");
                    break;
                } else if (cmd.equals("목록")) {

                    boolean hasAnyActiveQuotes = false;
                    for (int i = 0; i < lastId; i++) {
                        if (wiseSayings[i] != null) {
                            hasAnyActiveQuotes = true;
                            break;
                        }
                    }

                    if (!hasAnyActiveQuotes) { // 유효한 명언이 하나도 없는 경우
                        System.out.println("등록된 명언이 없습니다.");
                        continue;
                    }
                    System.out.println("번호 / 작가 / 명언");
                    System.out.println("----------------------");

                    for (int i = lastId; i >= 1; i--) {
                        WiseSaying wiseSaying = wiseSayings[i - 1];
                        if (wiseSaying != null) {
                            System.out.printf("%d / %s / %s\n", wiseSaying.id, wiseSaying.author, wiseSaying.content);
                        }
                    }
                } else if (cmd.equals("등록")) {
                    System.out.print("명언 : ");
                    String wiseSayingContent = scanner.nextLine().trim();
                    System.out.print("작가 : ");
                    String wiseSayingAuthor = scanner.nextLine().trim();

                    int id = ++lastId;
                    saveLastId(lastId);

                    WiseSaying wiseSaying = new WiseSaying(id, wiseSayingContent, wiseSayingAuthor);

                    wiseSayings[id - 1] = wiseSaying;
                    saveWiseSayingToFile(wiseSaying);

                    System.out.println("%d번 명언이 등록되었습니다.".formatted(id));

                } else if (cmd.startsWith("삭제?id=")) {
                    String idStr = cmd.substring("삭제?id=".length());
                    int idToDelete = Integer.parseInt(idStr);

                    if (idToDelete > 0 && idToDelete <= lastId && wiseSayings[idToDelete - 1] != null) {
                        wiseSayings[idToDelete - 1] = null;
                        deleteWiseSayingFile(idToDelete);
                        System.out.println(idToDelete + "번 명언이 삭제되었습니다.");
                    } else {
                        System.out.println(idToDelete + "번 명언은 존재하지 않습니다.");
                    }

                } else if (cmd.startsWith("수정?id=")) {

                    String idStr = cmd.substring("수정?id=".length());
                    int idToModify = Integer.parseInt(idStr);

                    WiseSaying original = null;

                    if (idToModify > 0 && idToModify <= lastId) {
                        original = wiseSayings[idToModify - 1];
                    }
                    if (original != null) {

                        System.out.println("명언(기존) : " + original.content);
                        System.out.print("명언 : ");
                        String newContent = scanner.nextLine().trim();

                        System.out.println("작가(기존) : " + original.author); // 직접 필드 접근
                        System.out.print("작가 : ");
                        String newAuthor = scanner.nextLine().trim();

                        original.content = newContent;
                        original.author = newAuthor;

                        saveWiseSayingToFile(original);

                        System.out.println(idToModify + "번 명언이 수정되었습니다.");
                    } else {
                        System.out.println(idToModify + "번 명언은 존재하지 않습니다.");
                    }

                } else if (cmd.equals("빌드")) {
                    buildDataJson(wiseSayings, wiseSayingsLastIndex);
                    System.out.println("data.json 파일의 내용이 갱신되었습니다.");
                }

            }

        }
    }

}