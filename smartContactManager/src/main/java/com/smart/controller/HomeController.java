package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.validation.Valid;

@Controller
public class HomeController {
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	@Autowired
	private UserRepository userRepository;

	@RequestMapping("/")
	public String home(Model model) {
		model.addAttribute("title", "Home - Smart Contact Manager");
		return "home";
	}

	@RequestMapping("/about")
	public String about(Model model) {
		model.addAttribute("title", "About - Smart Contact Manager");
		return "about";
	}

	@RequestMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("title", "Ragister - Smart Contact Manager");
		model.addAttribute("user", new User());
		return "signup";
	}

	//handler for registering user
	@PostMapping("/do_register")
	public String registerUser(
	        @Valid @ModelAttribute("user") User user,
	        BindingResult result1,
	        @RequestParam(value = "agreement", defaultValue = "false") boolean agreement,
	        Model model,
	        org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

	    try {
	        // First, handle field validation errors so they are shown on the same page.
	        if (result1.hasErrors()) {
	            System.out.println("Validation Error " + result1);
	            model.addAttribute("user", user);
	            return "signup"; // return view to show validation errors
	        }

	        // Then check agreement; if not agreed, show an inline error on the same page
	        if (!agreement) {
	            model.addAttribute("user", user);
	            model.addAttribute("message", new Message("You must agree to the terms and conditions", "alert-danger"));
	            return "signup";
	        }

	        user.setRole("ROLE_USER");
	        user.setEnabled(true);
	        user.setImageUrl("default.png");
            
	        // Encrypt the password before saving
	        user.setPassword(passwordEncoder.encode(user.getPassword()));
	        
	        System.out.println("Agreement " + agreement);
	        System.out.println("User " + user);
	        
	        User result = this.userRepository.save(user);

	        // Flash message (auto remove after redirect)
	        redirectAttributes.addFlashAttribute("message",
	                new Message("Successfully Registered !!", "alert-success"));

	        return "redirect:/signup";

	    } catch (Exception e) {

	        redirectAttributes.addFlashAttribute("message",
	                new Message("Something went wrong !! " + e.getMessage(), "alert-danger"));

	        return "redirect:/signup";
	    }
	}

//Handler for custom login
	@GetMapping("/signin")
	public String customLogin(Model model) {
		model.addAttribute("title", "Login Page");
		return "login";
	}
	
}