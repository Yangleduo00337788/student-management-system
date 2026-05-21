package com.student.auth.controller;

import com.student.auth.entity.SysConfig;
import com.student.auth.mapper.SysConfigMapper;
import com.student.common.core.base.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "系统配置")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigMapper sysConfigMapper;

    @Operation(summary = "获取系统配置")
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        List<SysConfig> list = sysConfigMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .eq("status", 1).eq("deleted", 0));
        Map<String, Object> config = new HashMap<>();
        for (SysConfig cfg : list) {
            String val = cfg.getConfigValue();
            switch (cfg.getConfigKey()) {
                case "enableRegistration":
                case "enableAiChat":
                case "enableRiskWarning":
                    config.put(cfg.getConfigKey(), "true".equals(val) || "1".equals(val));
                    break;
                case "sessionTimeout":
                case "maxUploadSize":
                    try { config.put(cfg.getConfigKey(), Integer.parseInt(val)); }
                    catch (NumberFormatException e) { config.put(cfg.getConfigKey(), val); }
                    break;
                default:
                    config.put(cfg.getConfigKey(), val != null ? val : "");
            }
        }
        return Result.success(config);
    }

    @Operation(summary = "更新系统配置")
    @PutMapping("/config")
    public Result<String> updateConfig(@RequestBody Map<String, Object> config) {
        for (Map.Entry<String, Object> entry : config.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            SysConfig existing = sysConfigMapper.selectOneByQuery(
                    com.mybatisflex.core.query.QueryWrapper.create()
                            .eq("config_key", key).eq("deleted", 0));
            if (existing != null) {
                existing.setConfigValue(value);
                sysConfigMapper.update(existing);
            } else {
                SysConfig stale = sysConfigMapper.selectOneByQuery(
                        com.mybatisflex.core.query.QueryWrapper.create()
                                .eq("config_key", key));
                if (stale != null) {
                    stale.setConfigValue(value);
                    stale.setStatus(1);
                    stale.setDeleted(0);
                    sysConfigMapper.update(stale);
                } else {
                    SysConfig newCfg = new SysConfig();
                    newCfg.setConfigKey(key);
                    newCfg.setConfigValue(value);
                    newCfg.setConfigGroup("system");
                    newCfg.setStatus(1);
                    newCfg.setDeleted(0);
                    sysConfigMapper.insert(newCfg);
                }
            }
        }
        return Result.success("保存成功");
    }
}
