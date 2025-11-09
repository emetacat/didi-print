package com.didiprint.service.impl;

import com.didiprint.entity.Printer;
import com.didiprint.mapper.PrinterMapper;
import com.didiprint.service.PrinterService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;

@Service
public class PrinterServiceImpl implements PrinterService {

    @Autowired
    private PrinterMapper printerMapper;

    @Override
    public Printer create(Printer printer) {
        printer.setCreatedAt(LocalDateTime.now());
        printerMapper.insert(printer);
        return printer;
    }

    @Override
    public Printer update(Long id, Printer printer) {
        printer.setId(id);
        printer.setUpdatedAt(LocalDateTime.now());
        printerMapper.updateById(printer);
        return printerMapper.selectById(id);
    }

    @Override
    public Printer findById(Long id) {
        return printerMapper.selectById(id);
    }

    @Override
    public Page<Printer> page(int page, int size, String keyword) {
        Page<Printer> p = new Page<>(page, size);
        QueryWrapper<Printer> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like("brand", keyword).or().like("model", keyword).or().like("paper_support", keyword);
        }
        return printerMapper.selectPage(p, qw);
    }

    @Override
    public boolean deleteById(Long id) {
        return printerMapper.deleteById(id) > 0;
    }
}
