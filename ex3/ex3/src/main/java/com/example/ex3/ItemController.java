package com.example.ex3;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private List<Item> items = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    @JacksonXmlRootElement(localName = "item")
    static class Item {

        private Long id;
        private String name;
        private int quantity;
        private double price;

        public Item() {
        }

        public Item(Long id, String name, int quantity, double price) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
            this.price = price;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }

    /*
     * =========================================================
     * PHẦN 1 - PHÂN TÍCH LOGIC
     * =========================================================
     *
     * 1. Vai trò của HTTP Status Codes
     *
     * HTTP Status Codes giúp client biết chính xác kết quả xử lý request.
     *
     * Ví dụ:
     * - 200 OK -> Thành công
     * - 201 Created -> Tạo mới thành công
     * - 204 No Content -> Xóa thành công
     * - 404 Not Found -> Không tìm thấy dữ liệu
     *
     * Nhờ đó client có thể:
     * - Hiển thị thông báo đúng
     * - Xử lý lỗi chính xác
     * - Đồng bộ dữ liệu dễ dàng
     *
     *
     * 2. Tác hại khi trả về null thay vì ResponseEntity + HttpStatus
     *
     * Nếu API trả về null hoặc {}
     * client sẽ không biết:
     * - Dữ liệu rỗng do lỗi
     * - Hay do không tồn tại
     * - Hay server xử lý thất bại
     *
     * Điều này gây:
     * - Khó debug
     * - Khó xử lý lỗi
     * - Dễ gây crash phía client
     *
     * Vì vậy cần dùng:
     * ResponseEntity + HttpStatus.NOT_FOUND
     *
     *
     * 3. Vai trò của Jackson Dataformat XML
     *
     * Spring Boot mặc định hỗ trợ JSON.
     *
     * Muốn trả về XML cần thêm dependency:
     * jackson-dataformat-xml
     *
     * Dependency này giúp:
     * - Chuyển object Java sang XML
     * - Hỗ trợ Content Negotiation
     * - Trả dữ liệu theo header Accept
     *
     * Ví dụ:
     * Accept: application/json -> trả JSON
     * Accept: application/xml  -> trả XML
     *
     */


    /*
     * =========================================================
     * PHẦN 2 - THỰC THI API
     * =========================================================
     */


    // GET Item theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {

        Optional<Item> item = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (item.isPresent()) {
            return new ResponseEntity<>(
                    item.get(),
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }


    // POST tạo Item mới
    @PostMapping
    public ResponseEntity<Item> createItem(@RequestBody Item item) {

        item.setId(nextId.getAndIncrement());

        items.add(item);

        return new ResponseEntity<>(
                item,
                HttpStatus.CREATED
        );
    }


    // PUT cập nhật Item
    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(
            @PathVariable Long id,
            @RequestBody Item updatedItem
    ) {

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {

            Item item = existingItem.get();

            item.setName(updatedItem.getName());
            item.setQuantity(updatedItem.getQuantity());
            item.setPrice(updatedItem.getPrice());

            return new ResponseEntity<>(
                    item,
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }


    // DELETE Item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {

            items.remove(existingItem.get());

            return new ResponseEntity<>(
                    HttpStatus.NO_CONTENT
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }
}