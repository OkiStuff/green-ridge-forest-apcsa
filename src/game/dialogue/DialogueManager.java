package game.dialogue;

import assets.Fonts;
import assets.Images;
import dev.pikostudios.muzzle.bridge.*;
import org.newdawn.slick.Sound;
import org.newdawn.slick.TrueTypeFont;
import utils.helpers.InputHelper;
import utils.muzzle.SceneManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DialogueManager
{
    //dialogue states
    private static final int TYPING = 0;
    private static final int WAITING_FOR_INPUT = 1;
    private static final int SHOWING_CHOICES = 2;
    private static final int FINISHED = 3;

    //text parameters
    private float textX;
    private float textY;
    private float textSpeed;
    private float textTimer;
    private int currentCharIndex;
    private int currentDialogueIndex;
    private int currentState;
    private List<String> dialogueLines;
    private boolean isActive;

    //speaker parameters
    private String currentSpeaker;
    private Map<String, DialogueProperties> speakerProperties;

    //current textbox features
    private Sprite currentTextbox;
    private Sprite currentFace;
    private Font currentFont;
    private Sound currentSound;
    private Tint currentTint;
    private boolean showFace;

    //choice system
    private List<String> choiceOptions;
    private int selectedChoiceIndex;
    private boolean[] choiceNotifiers;
    private Font choiceFont;
    private boolean showChoicesAtEnd;

    //settings
    private boolean skipWithClick;
    private float textPadding;
    private int maxCharsPerLine;
    private int maxLines;

    //scroll indicators
    private boolean showScrollIndicator;
    private float indicatorBlinkTimer;
    private boolean indicatorVisible;

    //text wrapping
    private List<String> wrappedLines;
    private int currentWrappedLineIndex;
    public DialogueManager(Applet applet)
    {
        this.textX = 80;
        this.textY = (float) (applet.getHeight() * 3) /4 + 20;
        this.textSpeed = 20; //cps
        this.textTimer = 0;
        this.currentCharIndex = 0;
        this.currentDialogueIndex = 0;
        this.currentState = FINISHED;
        this.dialogueLines = new ArrayList<>();
        this.wrappedLines = new ArrayList<>();
        this.currentWrappedLineIndex = 0;
        this.isActive = false;
        this.showFace = true;
        this.showChoicesAtEnd = false;

        //text settings
        this.textPadding = 40;
        this.maxCharsPerLine = 35;
        this.maxLines = 3;
        this.skipWithClick = true;

        //init speaker properties
        this.speakerProperties = new HashMap<>();
        setupSpeakerProperties();

        //indicator settings
        this.showScrollIndicator = true;
        this.indicatorBlinkTimer = 0;
        this.indicatorVisible = true;

        //init choice system
        this.choiceOptions = new ArrayList<>();
        this.selectedChoiceIndex = 0;
        this.choiceNotifiers = new boolean[0];
        try
        {
            this.choiceFont = Fonts.typeMachine;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            //default to system font if loading bugs out
            this.choiceFont = Fonts.arial;
        }
    }

    private void setupSpeakerProperties()
    {
        //set different speaker properties for each character

        //monster
        DialogueProperties monsterProps = new DialogueProperties();
        monsterProps.font = Fonts.monster;
        monsterProps.sound = FlavorNoise.monster;
        monsterProps.textbox = Images.Textbox.monsterTB;
        monsterProps.face = Images.Face.monsterFace;
        monsterProps.textTint = Tint.BLACK;
        speakerProperties.put("monster", monsterProps);

        //tom (renamed to alias michael)
        DialogueProperties michaelProps = new DialogueProperties();
        michaelProps.font = Fonts.typeMachine;
        michaelProps.sound = FlavorNoise.tom;
        michaelProps.textbox = Images.Textbox.defaultTB;
        michaelProps.face = Images.Face.tomFace; // Using Tom's face for Michael
        michaelProps.textTint = Tint.WHITE;
        speakerProperties.put("michael", michaelProps);
        //backward compatibility
        speakerProperties.put("tom", michaelProps);

        //game
        DialogueProperties gameProps = new DialogueProperties();
        gameProps.font = Fonts.typeMachine;
        gameProps.sound = FlavorNoise.game;
        gameProps.textbox = Images.Textbox.defaultTB;
        gameProps.face = null; //game = no face!
        gameProps.textTint = Tint.WHITE;
        speakerProperties.put("game", gameProps);

        //narration
        DialogueProperties narrationProps = new DialogueProperties();
        narrationProps.font = Fonts.colatera;
        narrationProps.sound = FlavorNoise.narration;
        narrationProps.textbox = Images.Textbox.defaultTB;
        narrationProps.face = null; //narration = no face!
        narrationProps.textTint = Tint.GRAY;
        speakerProperties.put("narration", narrationProps);

        //laura
        DialogueProperties lauraProps = new DialogueProperties();
        lauraProps.font = Fonts.fragmentCore;
        lauraProps.sound = FlavorNoise.laura;
        lauraProps.textbox = Images.Textbox.defaultTB;
        lauraProps.face = Images.Face.lauraFace;
        lauraProps.textTint = new Tint(230, 180, 180 ,255);
        speakerProperties.put("laura", lauraProps);

        //claire
        DialogueProperties claireProps = new DialogueProperties();
        claireProps.font = Fonts.fragmentCore;
        claireProps.sound = FlavorNoise.claire;
        claireProps.textbox = Images.Textbox.defaultTB;
        claireProps.face = Images.Face.claireFace;
        claireProps.textTint = new Tint(180, 180, 230, 255);
        speakerProperties.put("claire", claireProps);
    }

    public void startDialogue(Applet applet, String speaker, List<String> lines)
    {
        this.currentSpeaker = speaker.toLowerCase();
        this.dialogueLines = lines;
        this.currentDialogueIndex = 0;
        this.currentCharIndex = 0;
        this.textTimer = 0;
        this.currentState = TYPING;
        this.isActive = true;

        //set current speaker properties
        DialogueProperties props = speakerProperties.get(currentSpeaker);
        if (props == null)
        {
            //default
            props = speakerProperties.get("game");
        }

        this.currentFont = props.font;
        this.currentSound = props.sound;
        this.currentTextbox = props.textbox;
        this.currentFace = props.face;
        this.currentTint = props.textTint;

        //adjust width based on screen size
        float availableWidth = applet.getWidth() - textX - textPadding;

        //wrap on the first line
        if (!dialogueLines.isEmpty())
        {
            wrapDialogueLine(dialogueLines.getFirst(), availableWidth);
        }
    }

    public void update(Applet applet)
    {
        if (!isActive) return;

        double deltaSeconds = applet.getDeltaTime();

        //update indicator blink
        if (showScrollIndicator && (currentState == WAITING_FOR_INPUT || currentState == SHOWING_CHOICES))
        {
            indicatorBlinkTimer += deltaSeconds;
            if (indicatorBlinkTimer >= 0.5f)
            {
                indicatorBlinkTimer = 0;
                indicatorVisible = !indicatorVisible;
            }
        }

        switch (currentState)
        {
            case TYPING:
                textTimer += deltaSeconds;

                //check for new character display
                float timePerChar = 1.0f / textSpeed;
                if (textTimer >= timePerChar)
                {
                    textTimer -= timePerChar;

                    if (currentCharIndex < getCurrentDialogueLine().length())
                    {
                        //flavor noise
                        if (currentSound != null && !isWhitespace(getCurrentDialogueLine().charAt(currentCharIndex)))
                        {
                            currentSound.play(1.0f, 0.2f);
                        }

                        currentCharIndex++;

                        //check if finished typing line
                        if (currentCharIndex >= getCurrentDialogueLine().length())
                        {
                            //check for more needed wrapped lines
                            if (currentWrappedLineIndex < wrappedLines.size() - 1)
                            {
                                //auto-next to wrapped lines
                                currentWrappedLineIndex++;
                                currentCharIndex = 0;
                                textTimer = 0;
                                //stay in typing state
                            }
                            else
                            {
                                //last wrapped line, wait for input
                                currentState = WAITING_FOR_INPUT;
                            }
                        }
                    }
                }
                break;

            case WAITING_FOR_INPUT:
                break;

            case SHOWING_CHOICES:

                if (InputHelper.isKeyPressed(applet, Input.KEY_UP))
                {
                    selectedChoiceIndex = (selectedChoiceIndex - 1 + choiceOptions.size()) % choiceOptions.size();
                    FlavorNoise.game.play(1.0f, 0.3f);
                }

                if (InputHelper.isKeyPressed(applet, Input.KEY_DOWN))
                {
                    selectedChoiceIndex = (selectedChoiceIndex + 1) % choiceOptions.size();
                    FlavorNoise.game.play(1.0f, 0.3f);
                }

                if (InputHelper.isKeyPressed(applet, Input.KEY_SPACE) || InputHelper.isKeyPressed(applet, Input.KEY_ENTER))
                {
                    //set notifier for a choice
                    if (selectedChoiceIndex >= 0 && selectedChoiceIndex < choiceNotifiers.length)
                    {
                        choiceNotifiers[selectedChoiceIndex] = true;
                    }

                    //move to next dialogue or finish
                    currentDialogueIndex++;
                    currentCharIndex = 0;
                    currentWrappedLineIndex = 0;
                    textTimer = 0;

                    //check if dialogue has finished
                    if (currentDialogueIndex >= dialogueLines.size())
                    {
                        currentState = FINISHED;
                    }
                    else
                    {
                        //where text should go based on screen size
                        float availableWidth = applet.getWidth() - textX - textPadding;
                        //wrap next dialogue line
                        wrapDialogueLine(dialogueLines.get(currentDialogueIndex), availableWidth);
                        currentState = TYPING;
                    }
                }
                break;

            case FINISHED:
                isActive = false;
                break;
        }

        //handle input for advancing dialogue (not for choices)
        if (InputHelper.isKeyPressed(applet, Input.KEY_SPACE) || InputHelper.isKeyPressed(applet, Input.KEY_ENTER) && currentState != SHOWING_CHOICES)
        {
            handleAdvanceInput(applet);
        }

        //if (skipWithClick && Input.mousePressed(applet, Input.MOUSE_BUTTON_LEFT) && currentState != SHOWING_CHOICES)
       // {
        //    handleAdvanceInput(applet);
        //}
    }

    private void handleAdvanceInput(Applet applet)
    {
        switch (currentState)
        {
            case TYPING:
                //skip to end of current dialogue line (including all wrapped parts)
                currentWrappedLineIndex = wrappedLines.size() - 1;
                currentCharIndex = getCurrentDialogueLine().length();
                currentState = WAITING_FOR_INPUT;
                break;

            case WAITING_FOR_INPUT:
                //move to next dialogue line
                currentDialogueIndex++;
                currentCharIndex = 0;
                currentWrappedLineIndex = 0;
                textTimer = 0;

                //where text should go based on screen size
                float availableWidth = applet.getWidth() - textX - textPadding;

                //did we reach the end of the dialogue yet
                if (currentDialogueIndex >= dialogueLines.size())
                {
                    //if choices showing at end, show now
                    if (showChoicesAtEnd && !choiceOptions.isEmpty())
                    {
                        currentState = SHOWING_CHOICES;
                        selectedChoiceIndex = 0; //reset selection to choice uno
                        showChoicesAtEnd = false; //reset flag
                    }
                    else
                    {
                        currentState = FINISHED;
                    }
                }
                else
                {
                    //wrap next dialogue line
                    wrapDialogueLine(dialogueLines.get(currentDialogueIndex), availableWidth);
                    currentState = TYPING;
                }
                break;

            case FINISHED:
                isActive = false;
                break;
        }
    }

    private void wrapDialogueLine(String line, float availableWidth)
    {
        wrappedLines.clear();
        currentWrappedLineIndex = 0;

        //empty line? add as is
        if (line.isEmpty())
        {
            wrappedLines.add("");
            return;
        }

        //split line into words
        String[] words = line.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words)
        {
            //does this word go out of bounds
            String testLine = currentLine.toString() + (currentLine.length() > 0 ? " " : "") + word;
            float lineWidth = testLine.length() * 25;

            if (lineWidth <= availableWidth)
            {
                //ok it fits, add it to the current line
                if (currentLine.length() > 0)
                {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            }
            else
            {
                //nah bruh it don't fit put it in the next line
                wrappedLines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            }
        }

        //add our last line if it ain't empty
        if (currentLine.length() > 0)
        {
            wrappedLines.add(currentLine.toString());
        }

        //if no lines were added (edge case), add an empty line
        if (wrappedLines.isEmpty())
        {
            wrappedLines.add("");
        }
    }

    public void render(Applet applet, SceneManager manager)
    {
        if (!isActive) return;

        //textbox
        float x = 0;
        float y = (float) (applet.getHeight() * 2) /3;
        float width = applet.getWidth();
        float height = (float) applet.getHeight() / 3;

        currentTextbox.drawResized(applet, x, y, (int) width, (int) height, Tint.WHITE);

        //draw face if required
        if (showFace && currentFace != null)
        {
            //positioned at top left
            float faceX = x + 20;
            float faceY = y + 20;
            float faceSizeW = 256;
            float faceSizeH = 192;

            currentFace.drawResized(applet, faceX, faceY, (int) faceSizeW, (int) faceSizeH,Tint.WHITE);

            textX = faceX + faceSizeW + 30;
        }
        else
        {
            textX = 80;
        }

        float lineHeight = 42 + 5;

        //draw every single completed wrapped line before the current one
        for (int i = 0; i < currentWrappedLineIndex; i++)
        {
            Text.draw(applet, wrappedLines.get(i), textX, textY + (i * lineHeight), 42, currentFont, currentTint);
        }

        //draw current wrapped line with current char count
        String displayText = getCurrentDialogueLine().substring(0, currentCharIndex);
        Text.draw(applet, displayText, textX, textY + (currentWrappedLineIndex * lineHeight), 42, currentFont, currentTint);

        //draw scroll indicator if needed (+adjustments)
        if (showScrollIndicator && currentState == WAITING_FOR_INPUT && indicatorVisible)
        {
            Text.draw(applet,"-", textX + (displayText.length() * 42) + 10, textY + (currentWrappedLineIndex * lineHeight), 42, currentFont, currentTint);
        }

        //draw the choices in choice state
        if (currentState == SHOWING_CHOICES)
        {
            renderChoices(applet, x, y, width, height);
        }
    }

    private void renderChoices(Applet applet, float x, float y, float width, float height)
    {
        if (choiceOptions.isEmpty()) return;

        //positioning for choices
        float choiceX = x + width / 4;
        float choiceY = y + 120;
        float choiceSpacing = 40;

        for (int i = 0; i < choiceOptions.size(); i++)
        {
            String choice = choiceOptions.get(i);

            //selection arrow
            if (i == selectedChoiceIndex)
            {
                Text.draw(applet, "> ", choiceX - 30, choiceY + (i * choiceSpacing), 42, currentFont, Tint.YELLOW);
            }

            if(i == selectedChoiceIndex)
            {
                currentTint = Tint.YELLOW;
            }
            else currentTint = Tint.WHITE;

            Text.draw(applet, choice, choiceX, choiceY + (i * choiceSpacing), 42, currentFont, currentTint);
        }
    }

    private String getCurrentDialogueLine()
    {
        if (currentDialogueIndex >= 0 && currentDialogueIndex < dialogueLines.size())
        {
            if (!wrappedLines.isEmpty() && currentWrappedLineIndex < wrappedLines.size())
            {
                return wrappedLines.get(currentWrappedLineIndex);
            }
            //return the og line as a fallback
            return dialogueLines.get(currentDialogueIndex);
        }
        return "";
    }

    private boolean isWhitespace(char c)
    {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    public boolean isActive()
    {
        return isActive;
    }

    public void setShowFace(boolean show)
    {
        this.showFace = show;
    }

    public boolean isShowingFace()
    {
        return showFace;
    }

    public void setTextSpeed(float charsPerSecond)
    {
        this.textSpeed = charsPerSecond;
    }

    public boolean isShowingChoices()
    {
        return currentState == SHOWING_CHOICES;
    }

    public boolean[] showChoices(List<String> choices)
    {
        this.choiceOptions = new ArrayList<>(choices);
        this.choiceNotifiers = new boolean[choices.size()];
        this.showChoicesAtEnd = true;

        //if dialogue lines ended, show choices
        if (currentDialogueIndex >= dialogueLines.size() - 1 &&
                currentState == WAITING_FOR_INPUT &&
                currentCharIndex >= getCurrentDialogueLine().length())
        {
            currentState = SHOWING_CHOICES;
            selectedChoiceIndex = 0;
            showChoicesAtEnd = false;
        }

        return choiceNotifiers;
    }

    public void clearChoices()
    {
        this.choiceOptions.clear();
        this.choiceNotifiers = new boolean[0];
        this.showChoicesAtEnd = false;
    }

    private class DialogueProperties
    {
        public Font font;
        public Sound sound;
        public Sprite textbox;
        public Sprite face;
        public Tint textTint;
    }
}