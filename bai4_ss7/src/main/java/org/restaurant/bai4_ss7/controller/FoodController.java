package org.restaurant.bai4_ss7.controller;

import org.restaurant.bai4_ss7.modal.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/food")
public class FoodController {

    private static List<Food> foodList = new ArrayList<>();
    private static int idCounter = 1;
    @ModelAttribute("categories")
    public List<String> getCategories() {
        return Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");
    }

    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("food", new Food());
        return "food-add";
    }
    @PostMapping("/add")
    public String addFood(@ModelAttribute Food food,
                          @RequestParam("image") MultipartFile file,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ảnh!");
            return "food-add";
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null ||
                !(originalName.endsWith(".jpg") || originalName.endsWith(".png") || originalName.endsWith(".jpeg"))) {
            model.addAttribute("error", "Chỉ chấp nhận file ảnh!");
            return "food-add";
        }

        if (food.getPrice() < 0) {
            model.addAttribute("error", "Giá phải >= 0");
            return "food-add";
        }

        try {
            String uploadDir = "C:/RikkeiFood_Temp/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            String uniqueName = System.currentTimeMillis() + "_" + originalName;

            File dest = new File(uploadDir + uniqueName);
            file.transferTo(dest);
            food.setImagePath(dest.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
        food.setId(idCounter++);
        foodList.add(food);
        redirectAttributes.addFlashAttribute("success", "Thêm món thành công!");
        return "redirect:/food/detail?id=" + food.getId();
    }
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") int id, Model model) {
        Food found = null;
        for (Food f : foodList) {
            if (f.getId() == id) {
                found = f;
                break;
            }
        }
        model.addAttribute("food", found);
        return "food-detail";
    }
}
