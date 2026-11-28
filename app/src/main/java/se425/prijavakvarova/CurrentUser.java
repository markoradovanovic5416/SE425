package se425.prijavakvarova;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUser {

    @ModelAttribute
    public void currentUser(Authentication authentication, Model model) {
        boolean loggedIn = false;
        boolean isManager = false;
        boolean isResident = false;

        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            loggedIn = true;
            model.addAttribute("currentEmail", authentication.getName());
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                if (authority.getAuthority().equals("ROLE_MANAGER")) {
                    isManager = true;
                }
                if (authority.getAuthority().equals("ROLE_RESIDENT")) {
                    isResident = true;
                }
            }
        }
        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("isManager", isManager);
        model.addAttribute("isResident", isResident);
    }
}
