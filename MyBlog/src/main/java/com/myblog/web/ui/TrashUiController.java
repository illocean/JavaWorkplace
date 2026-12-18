package com.myblog.web.ui;

import com.myblog.service.TrashService;
import com.myblog.web.ui.view.TrashBlogVm;
import com.myblog.web.ui.view.TrashUserVm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class TrashUiController {

    private final TrashService trashService;

    public TrashUiController(TrashService trashService) {
        this.trashService = trashService;
    }

    @GetMapping("/trash")
    public String trash(@RequestParam(name = "flash", required = false) String flash, Model model) {
        List<TrashUserVm> users = trashService.listDeletedUsers().stream()
                .map(u -> new TrashUserVm(u.id(), u.name(), UiFormat.timeAgo(u.deletedAt())))
                .toList();
        List<TrashBlogVm> blogs = trashService.listDeletedBlogs().stream()
                .map(b -> new TrashBlogVm(b.id(), b.title(), b.authorName(), UiFormat.timeAgo(b.deletedAt())))
                .toList();

        model.addAttribute("trashUsers", users);
        model.addAttribute("trashBlogs", blogs);
        model.addAttribute("flash", flash);
        return "trash";
    }
}
