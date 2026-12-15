package net.borisshoes.limitedafk.gui;

import eu.pb4.sgui.api.ClickType;
import eu.pb4.sgui.api.elements.GuiElement;
import net.borisshoes.borislib.gui.GraphicalItem;
import net.borisshoes.limitedafk.TestBootstrap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaptchaGuiTest {
   private static final boolean[] MODES = {true, false};
   private static final int GOAL_SLOT = 4;
   private static final int FIRST_ANSWER_SLOT = 9;

   // A captcha needs no player until it is opened, so it is built and answered here without one. Closing for real
   // needs the player, so the test only records that the captcha asked to close.
   private static class TestCaptcha extends CaptchaGui {
      private boolean closed = false;

      TestCaptcha(boolean mode, int numPuzzles){
         super(null, mode, numPuzzles);
         build();
      }

      @Override
      public void close(boolean skipSync){
         closed = true;
      }

      void click(int index){
         onAnyClick(index, ClickType.MOUSE_LEFT, ContainerInput.PICKUP);
      }
   }

   @BeforeAll
   static void bootstrap(){
      TestBootstrap.init();
   }

   private static ItemStack stack(CaptchaGui gui, int index){
      return gui.getGuiElement(index).getItemStack();
   }

   private static String translationKey(ItemStack stack){
      return ((TranslatableContents) stack.getHoverName().getContents()).getKey();
   }

   // What the goal's name asks the player for: the item named after the goal, or the item that looks like it
   private static List<Integer> answers(CaptchaGui gui){
      ItemStack goal = stack(gui, GOAL_SLOT);
      boolean byName = translationKey(goal).equals("text.limitedafk.captcha_goal_name");
      List<Integer> answers = new ArrayList<>();
      for(int i = FIRST_ANSWER_SLOT; i < gui.getSize(); i++){
         ItemStack stack = stack(gui, i);
         String shown = byName ? translationKey(stack) : stack.getItem().getDescriptionId();
         if(shown.equals(goal.getItem().getDescriptionId())){
            answers.add(i);
         }
      }
      return answers;
   }

   private static int wrongAnswer(CaptchaGui gui){
      List<Integer> answers = answers(gui);
      for(int i = FIRST_ANSWER_SLOT; i < gui.getSize(); i++){
         if(!answers.contains(i)) return i;
      }
      return fail("Every slot answers the puzzle");
   }

   @Test
   void everyPuzzleHasAnAnswer(){
      for(boolean mode : MODES){
         TestCaptcha gui = new TestCaptcha(mode, 2);
         for(int i = 0; i < 20; i++){
            gui.build();
            assertFalse(answers(gui).isEmpty());
         }
      }
   }

   @Test
   void everyItemOptsOutOfTooltipLineSplitting(){
      // 26.4 wraps long tooltip lines unless the stack opts out; nothing else about the tooltips changes
      for(boolean mode : MODES){
         TestCaptcha gui = new TestCaptcha(mode, 2);
         for(int i = 0; i < gui.getSize(); i++){
            assertEquals(GraphicalItem.NO_SPLIT_TOOLTIP, stack(gui, i).get(DataComponents.TOOLTIP_DISPLAY), "slot " + i);
         }
      }
   }

   @Test
   void answeringEveryPuzzlePassesTheCaptcha(){
      // A captcha has 2 to 7 puzzles, and answering that many passes it
      for(boolean mode : MODES){
         for(int numPuzzles = 2; numPuzzles <= 7; numPuzzles++){
            TestCaptcha gui = new TestCaptcha(mode, numPuzzles);
            for(int i = 0; i < numPuzzles; i++){
               assertFalse(gui.closed, numPuzzles + " puzzles, answer " + (i + 1));
               gui.click(answers(gui).getFirst());
            }
            assertTrue(gui.closed, numPuzzles + " puzzles");
            assertFalse(gui.captchaFail, numPuzzles + " puzzles");
         }
      }
   }

   @Test
   void aWrongAnswerFailsTheCaptcha(){
      for(boolean mode : MODES){
         TestCaptcha gui = new TestCaptcha(mode, 2);
         gui.click(answers(gui).getFirst());
         gui.click(wrongAnswer(gui));
         assertTrue(gui.closed);
         assertTrue(gui.captchaFail);
         assertFalse(gui.captchaTimeout);
      }
   }

   @Test
   void clicksOutsideTheAnswersAreIgnored(){
      TestCaptcha gui = new TestCaptcha(true, 2);
      GuiElement goal = gui.getGuiElement(GOAL_SLOT);
      gui.click(0);
      gui.click(GOAL_SLOT);
      gui.click(gui.getSize() + 5); // The player's own inventory
      assertFalse(gui.closed);
      assertSame(goal, gui.getGuiElement(GOAL_SLOT));
   }

   @Test
   void anUnansweredCaptchaTimesOutAfterTwoMinutes(){
      TestCaptcha gui = new TestCaptcha(false, 2);
      for(int i = 0; i < 20 * 120 - 1; i++){
         gui.onTick();
      }
      assertFalse(gui.closed);
      gui.onTick();
      assertTrue(gui.closed);
      assertTrue(gui.captchaTimeout);
      assertTrue(gui.captchaFail);
   }
}
