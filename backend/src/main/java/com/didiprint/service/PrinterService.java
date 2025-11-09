package com.didiprint.service;

import com.didiprint.entity.Printer;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface PrinterService {
    Printer create(Printer printer);
    Printer update(Long id, Printer printer);
    Printer findById(Long id);
    Page<Printer> page(int page, int size, String keyword);
    boolean deleteById(Long id);
}
