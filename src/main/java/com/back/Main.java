package com.back;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String command = "";
        ArrayList<Quote> quotes = new ArrayList<Quote>();
        int cnt = 0;
        final String DIR_PATH = "db/wiseSaying/";
        final String ID_PATH = DIR_PATH + "lastId.txt";

        // 폴더, 개수 넣는 파일 생성 및 읽어오기
        File idFile = new File(ID_PATH);
        isFileExists(new File(DIR_PATH));
        isFileExists(idFile);

        if (idFile.length() != 0) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(ID_PATH));
                String str = reader.readLine();
                if (str != null) {
                    cnt = Integer.parseInt(str.trim());
                }
            } catch (IOException | NumberFormatException e) {
                e.printStackTrace();
                cnt = 0;
            }
        }

        // TODO: 왜 이렇게 써야 하는지(new Main) 찾아서 정리하기
        String[] fileList = (new Main()).showFileList(DIR_PATH);
        for (String fileName : fileList) {
            if (fileName.matches("\\d\\.json")) {
                String jsonPath = DIR_PATH + fileName;
                try {
                    FileReader fr = new FileReader(jsonPath);
                    BufferedReader br = new BufferedReader(fr);
                    Quote q = parseJson(br); // TODO: 왜 static 이어야 하는지 알아보기
                    if (q != null) {
                        quotes.add(q);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        // 시스템 진행
        System.out.println("== 명언 앱 ==");
        while (!command.equals("종료")) {
            String quote = "";
            String author = "";

            System.out.print("명령) ");
            command = sc.nextLine().trim();

            if (command.equals("등록")) {
                System.out.print("명언: ");
                quote = sc.nextLine().trim();
                System.out.print("작가: ");
                author = sc.nextLine().trim();
                cnt++;

                Quote q = new Quote(cnt, author, quote);
                quotes.add(q);
                String quotePath = DIR_PATH + cnt + ".json";
                writeFile(quotePath, q.toJson());
                writeFile(ID_PATH, String.valueOf(cnt));
                System.out.println(cnt + "번 명언이 등록되었습니다.");
            }
            else if (command.equals("목록")) {
                System.out.println("번호 / 작가 / 명언");
                System.out.println("----------------------");
                for (int i = quotes.size() - 1; i >= 0; i--) {
                    System.out.println(quotes.get(i));
                }
            }
            else if (command.startsWith("삭제?id=")) {
                int idToRemove = Integer.parseInt(command.replace("삭제?id=", ""));
                String deletedPath = DIR_PATH + idToRemove + ".json";
                File deleteFile = new File(deletedPath);
                if (deleteFile.exists()) {
                    deleteFile.delete();
                }
                boolean removed = quotes.removeIf(q -> q.getId() == idToRemove);
                if (removed) {
                    System.out.println(idToRemove + "번 명언이 삭제되었습니다.");
                }
                else {
                    System.out.println(idToRemove + "번 명언은 존재하지 않습니다.");
                }

            }
            else if (command.startsWith("수정?id=")) {
                int idToUpdate = Integer.parseInt(command.replace("수정?id=", ""));
                Quote quoteToUpdate = null;
                for (Quote i : quotes) {
                    if (i.getId() == idToUpdate) {
                        quoteToUpdate = i;
                        break;
                    }
                }
                if (quoteToUpdate == null) {
                    System.out.println(idToUpdate + "번 명언은 존재하지 않습니다.");
                    continue;
                }
                System.out.println("명언(기존): " + quoteToUpdate.getContent());
                System.out.print("명언: ");
                quote = sc.nextLine().trim();
                System.out.println("작가(기존): " + quoteToUpdate.getAuthor());
                System.out.print("작가: ");
                author = sc.nextLine().trim();

                quoteToUpdate.setAuthor(author);
                quoteToUpdate.setContent(quote);
                writeFile(DIR_PATH + idToUpdate + ".json", quoteToUpdate.toJson());
            }
            else if (command.equals("빌드")) {
                String quotePath = DIR_PATH + "data.json";
                String jsonContent = buildJson(quotes);
                writeFile(quotePath, jsonContent);
                System.out.println("data.json 파일의 내용이 갱신되었습니다.");
            }
        }
        sc.close();
    }

    // TODO: 이후 util로 분리 필요
    private static void isFileExists(File file) {
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String[] showFileList(String path) throws Exception {
        File dir = new File(path);
        FilenameFilter filter = (dir1, name) -> name.endsWith(".json");
        String[] filenames = dir.list(filter);
        return filenames != null ? filenames : new String[0];
    }

    private static Quote parseJson(BufferedReader reader) throws IOException {
        int id = -1;
        String content = null;
        String author = null;
        String line;

        while ((line = reader.readLine()) != null) {
            String trimmedLine = line.trim();
            if (trimmedLine.startsWith("\"id\":")) {
                String idStr = trimmedLine.split(": ")[1].split(",")[0].trim();
                id = Integer.parseInt(idStr);
            }
            else if (trimmedLine.startsWith("\"content\":")) {
                content = trimmedLine.split(":")[1]
                        .replaceAll("\"", "")
                        .replaceAll(",", "")
                        .trim();
            }
            else if (trimmedLine.startsWith("\"author\":")) {
                author = trimmedLine.split(":")[1]
                        .replaceAll("\"", "")
                        .replaceAll("}", "")
                        .trim();
            }
        }

        if (id != -1 && content != null && author != null) {
            return new Quote(id, author, content);
        }
        reader.close();
        return null;
    }

    private static void writeFile (String filePath, String content) {
        try {
            FileWriter fw = new FileWriter(filePath, false);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(content);
            bw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // TODO: StringBuilder에 대해서 TIL 정리
    private static String buildJson (ArrayList<Quote> quotes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < quotes.size(); i++) {
            Quote q = quotes.get(i);
            String quoteJson = q.toJson();
            String replacedJson = quoteJson.replaceAll("\n", "\n\t");
            sb.append("\t").append(replacedJson);

            if (i < quotes.size() - 1) {
                sb.append(",\n");
            } else {
                sb.append("\n");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}