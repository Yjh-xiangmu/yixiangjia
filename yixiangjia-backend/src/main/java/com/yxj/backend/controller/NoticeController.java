package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Notice;
import com.yxj.backend.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeMapper noticeMapper;

    /** 查询所有公告（用户/商家端可见） */
    @GetMapping("/list")
    public Result<List<Notice>> list(@RequestParam(required = false) Integer type) {
        QueryWrapper<Notice> qw = new QueryWrapper<>();
        if (type != null) qw.eq("type", type);
        qw.orderByDesc("create_time");
        return Result.success(noticeMapper.selectList(qw));
    }

    /** 管理员发布公告 */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody Notice notice) {
        notice.setCreateTime(new Date());
        noticeMapper.insert(notice);
        return Result.success("公告已发布");
    }

    /** 管理员删除公告 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Integer id) {
        noticeMapper.deleteById(id);
        return Result.success("公告已删除");
    }

    /** 管理员更新公告 */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Integer id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeMapper.updateById(notice);
        return Result.success("公告已更新");
    }
}
