package game.dialogue;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class DialogueLoader
{

    //store loaded dialogue data
    private static Map<Integer, List<DialogueSequence>> dialogueByDay = new HashMap<>();
    private static Map<Integer, List<DialogueChoice>> choicesByDay = new HashMap<>();
    private static Map<String, List<DialogueSequence>> consequenceSequences = new HashMap<>();

    public static void loadDialogue(String filePath) throws IOException
    {
        String content = new String(Files.readAllBytes(Paths.get(filePath)));
        JSONObject root = new JSONObject(content);

        //clear previous data
        dialogueByDay.clear();
        choicesByDay.clear();
        consequenceSequences.clear();

        //load dialogue sequences
        JSONArray dialogueSequences = root.getJSONArray("dialogueSequences");
        for (int i = 0; i < dialogueSequences.length(); i++)
        {
            JSONObject daySequence = dialogueSequences.getJSONObject(i);
            int day = daySequence.getInt("day");

            List<DialogueSequence> dayDialogues = new ArrayList<>();
            JSONArray sequences = daySequence.getJSONArray("sequences");

            for (int j = 0; j < sequences.length(); j++)
            {
                JSONObject sequence = sequences.getJSONObject(j);
                String speaker = sequence.getString("speaker");


                List<String> lines = new ArrayList<>();
                JSONArray linesArray = sequence.getJSONArray("lines");
                for (int k = 0; k < linesArray.length(); k++) {
                    String line = linesArray.getString(k);
                    //empty line? skiiiipppp.
                    if (!line.trim().isEmpty())
                    {
                        lines.add(line);
                    }
                }

                DialogueSequence dialogueSequence = new DialogueSequence(speaker, lines);
                dayDialogues.add(dialogueSequence);
            }

            dialogueByDay.put(day, dayDialogues);
        }

        //load dialogue choices
        JSONArray dialogueChoices = root.getJSONArray("dialogueChoices");
        for (int i = 0; i < dialogueChoices.length(); i++)
        {
            JSONObject choiceDay = dialogueChoices.getJSONObject(i);
            int day = choiceDay.getInt("day");

            List<DialogueChoice> dayChoices = new ArrayList<>();
            JSONArray prompts = choiceDay.getJSONArray("prompts");

            for (int j = 0; j < prompts.length(); j++)
            {
                JSONObject prompt = prompts.getJSONObject(j);
                String speaker = prompt.getString("speaker");

                List<String> promptLines = new ArrayList<>();
                JSONArray linesArray = prompt.getJSONArray("lines");
                for (int k = 0; k < linesArray.length(); k++)
                {
                    promptLines.add(linesArray.getString(k));
                }

                List<String> options = new ArrayList<>();
                JSONArray choicesArray = prompt.getJSONArray("choices");
                for (int k = 0; k < choicesArray.length(); k++)
                {
                    options.add(choicesArray.getString(k));
                }

                List<DialogueConsequence> consequences = new ArrayList<>();
                if (prompt.has("consequences"))
                {
                    JSONArray consequencesArray = prompt.getJSONArray("consequences");
                    for (int k = 0; k < consequencesArray.length(); k++) {
                        JSONObject consequence = consequencesArray.getJSONObject(k);
                        String sequenceKey = consequence.getString("sequenceKey");
                        String consequenceSpeaker = consequence.getString("speaker");

                        List<String> consequenceLines = new ArrayList<>();
                        JSONArray consequenceLinesArray = consequence.getJSONArray("lines");
                        for (int l = 0; l < consequenceLinesArray.length(); l++)
                        {
                            consequenceLines.add(consequenceLinesArray.getString(l));
                        }

                        consequences.add(new DialogueConsequence(sequenceKey, consequenceSpeaker, consequenceLines));
                    }
                }

                DialogueChoice choice = new DialogueChoice(speaker, promptLines, options, consequences);
                dayChoices.add(choice);
            }

            choicesByDay.put(day, dayChoices);
        }

        //load consequence sequences (longer branching sequences)
        if (root.has("consequenceSequences"))
        {
            JSONObject sequencesObj = root.getJSONObject("consequenceSequences");
            Iterator<String> keys = sequencesObj.keys();

            while (keys.hasNext())
            {
                String key = keys.next();
                JSONArray sequences = sequencesObj.getJSONArray(key);
                List<DialogueSequence> sequenceList = new ArrayList<>();

                for (int i = 0; i < sequences.length(); i++)
                {
                    JSONObject sequence = sequences.getJSONObject(i);
                    String speaker = sequence.getString("speaker");

                    List<String> lines = new ArrayList<>();
                    JSONArray linesArray = sequence.getJSONArray("lines");
                    for (int j = 0; j < linesArray.length(); j++)
                    {
                        lines.add(linesArray.getString(j));
                    }

                    sequenceList.add(new DialogueSequence(speaker, lines));
                }

                consequenceSequences.put(key, sequenceList);
            }
        }

        System.out.println("Dialogue loaded successfully for " + dialogueByDay.size() + " days with " + consequenceSequences.size() + " consequence sequences");
    }

    public static List<DialogueSequence> getDialogueForDay(int day)
    {
        return dialogueByDay.getOrDefault(day, new ArrayList<>());
    }

    public static List<DialogueChoice> getChoicesForDay(int day)
    {
        return choicesByDay.getOrDefault(day, new ArrayList<>());
    }

    public static List<DialogueSequence> getConsequenceSequence(String key)
    {
        return consequenceSequences.getOrDefault(key, new ArrayList<>());
    }

    public static class DialogueSequence
    {
        public String speaker;
        public List<String> lines;

        public DialogueSequence(String speaker, List<String> lines)
        {
            this.speaker = speaker;
            this.lines = lines;
        }
    }

    public static class DialogueChoice
    {
        public String speaker;
        public List<String> promptLines;
        public List<String> options;
        public List<DialogueConsequence> consequences;

        public DialogueChoice(String speaker, List<String> promptLines, List<String> options)
        {
            this(speaker, promptLines, options, new ArrayList<>());
        }

        public DialogueChoice(String speaker, List<String> promptLines, List<String> options, List<DialogueConsequence> consequences)
        {
            this.speaker = speaker;
            this.promptLines = promptLines;
            this.options = options;
            this.consequences = consequences;
        }
    }

    public static class DialogueConsequence
    {
        public String sequenceKey;
        public String speaker;
        public List<String> lines;

        public DialogueConsequence(String sequenceKey, String speaker, List<String> lines)
        {
            this.sequenceKey = sequenceKey;
            this.speaker = speaker;
            this.lines = lines;
        }
    }
}
