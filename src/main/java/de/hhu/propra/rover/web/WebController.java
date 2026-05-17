package de.hhu.propra.rover.web;

import de.hhu.propra.rover.domain.Board;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@SessionAttributes({"board","currentSteps"})
@Controller
public class WebController {

    private void saveCookie(HttpServletResponse response, String name, Object value) {
        Cookie cookie = new Cookie(name, Objects.toString(value));
        cookie.setSecure(true);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    @ModelAttribute("board")
    public Board modelBoard(){
        return new Board();
    }

    @ModelAttribute("currentSteps")
    public int currentSteps(){return 0;}

    @GetMapping("/")
    public String main(Model model) {
        model.addAttribute("currentSteps",0);
        return "mainpage";
    }

    @GetMapping("/game")
    public String game(Model model,
            @CookieValue(name = "my_highscore", defaultValue = "-1") Integer highscore){
        model.addAttribute("highscore",highscore);
        return "game";
    }

    @GetMapping("/won")
    public String won(HttpServletResponse response,
                      @ModelAttribute("currentSteps") Integer currentSteps,
                      @ModelAttribute("board") Board board, Model model,
                      @CookieValue(name = "my_highscore", defaultValue = "-1") int highscore){

        if(currentSteps < highscore || highscore < 0) {
            saveCookie(response, "my_highscore", currentSteps);
            model.addAttribute("highscore",currentSteps);
        }

        board.reset();
        return "won";
    }

    @PostMapping("/game/{direction}")
    public String move(@PathVariable("direction") String direction,
                       @ModelAttribute("board") Board board,
                       @ModelAttribute("currentSteps")  int currentSteps,
                       RedirectAttributes redirectAttributes) {
        switch (direction) {
            case "up" -> board.moveUp();
            case "down" -> board.moveDown();
            case "left" -> board.moveLeft();
            case "right" -> board.moveRight();
            default -> throw new ResponseStatusException(HttpStatus.I_AM_A_TEAPOT);
        }
        redirectAttributes.addFlashAttribute("currentSteps", currentSteps+1);
        return board.isGameWon() ?
                "redirect:/won" :
                "redirect:/game";
    }

    @GetMapping("/reset")
    private String reset(@ModelAttribute("board") Board board, Model model){
        board.reset();
        model.addAttribute("currentSteps",0);
        return "game";
    }

}
