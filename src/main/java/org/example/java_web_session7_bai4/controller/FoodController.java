package org.example.java_web_session7_bai4.controller;

import org.example.java_web_session7_bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/food")
public class FoodController {
    List<Food> foodList = new ArrayList<>();

    // Hiển thị form
    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("categories", List.of("Khai vị", "Món chính", "Đồ uống"));
        return "food-form";
    }

    //thêm món
    @PostMapping("/add")
    public String addFood(
            @RequestParam String name,
            @RequestParam double price,
            @RequestParam String category,
            @RequestParam("image") MultipartFile file,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ảnh");
            return "food-form";
        }

        if (price < 0) {
            model.addAttribute("error", "Giá phải >= 0");
            return "food-form";
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !(originalName.endsWith(".jpg") ||
                        originalName.endsWith(".png") ||
                        originalName.endsWith(".jpeg"))) {

            model.addAttribute("error", "Sai cấu hình file");
            return "food-form";
        }

        //Tạo tên unique (UUID)
        String ext = originalName.substring(originalName.lastIndexOf("."));
        String newFileName = UUID.randomUUID() + ext;

        //Tạo folder nếu chưa có
        String uploadDir = "C:/RikkeiFood_Temp/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        //Lưu file
        try {
            file.transferTo(new File(uploadDir + newFileName));
        } catch (IOException e) {
            model.addAttribute("error", "Lỗi upload file");
            return "food-form";
        }

        //Lưu vào list
        Food food = new Food(name, price, category, uploadDir + newFileName);
        foodList.add(food);

        int index = foodList.size() - 1;

        //Redirect + truyền dữ liệu
        redirectAttributes.addFlashAttribute("success", "Thêm món thành công!");
        redirectAttributes.addAttribute("id", index);

        return "redirect:/food/detail";
    }

    // Trang chi tiết
    //Dùng @RequestParam để nhận ID
    //Dùng Model để truyền đối tượng Food sang View
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") int id, Model model) {

        if (id < 0 || id >= foodList.size()) {
            model.addAttribute("error", "Không tìm thấy món");
            return "food-detail";
        }

        model.addAttribute("food", foodList.get(id));
        return "food-detail";
    }
}
