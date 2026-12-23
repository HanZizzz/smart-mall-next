package com.tongxin.smartmall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.entity.TagDictionary;
import com.tongxin.smartmall.domain.dto.tag.TagDictionaryQueryDTO;
import com.tongxin.smartmall.domain.dto.tag.TagTreeQueryDTO;
import com.tongxin.smartmall.domain.bo.tag.TagDictionaryQueryBo;
import com.tongxin.smartmall.domain.bo.tag.TagTreeQueryBo;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.TagTreeVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.ITagDictionaryService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Title: TagDictionaryController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller.admin
 * @Date: 2026/3/11 09:30
 * @Description: 标签字典管理控制器
 */
@Slf4j
@Tag(name = "标签字典管理", description = "标签字典相关接口")
@RestController
@RequestMapping("/admin/tag-dictionary")
@RequiredArgsConstructor
public class TagDictionaryController {

    private final ITagDictionaryService tagDictionaryService;
    private final TokenWhitelistService tokenWhitelistService;

    /**
     * 分页查询标签字典列表
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param queryDTO 查询条件
     * @return 分页查询结果
     */
    @Operation(summary = "分页查询标签字典列表", description = "分页查询标签字典列表，支持按类型和名称筛选")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"records\": [], \"total\": 0, \"size\": 10, \"current\": 1, \"pages\": 0}}"))),
            @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"分页查询标签字典列表失败\", \"data\": null}")))
    })
    @GetMapping("/page")
    public HttpResponseEntity<?> pageTagDictionaryList(HttpServletRequest request,
                                                       HttpServletResponse response,
                                                       @ModelAttribute TagDictionaryQueryDTO queryDTO) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // 转换为BO
            TagDictionaryQueryBo queryBo = new TagDictionaryQueryBo();
            BeanUtils.copyProperties(queryDTO, queryBo);
            queryBo.setIp(clientIp);

            IPage<TagDictionary> pageTagList = tagDictionaryService.pageTagDictionaryList(queryBo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(pageTagList);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("分页查询标签字典列表失败，页码：{}，页大小：{}，标签类型：{}，标签名称：{}，IP：{}，错误信息：{}",
                    queryDTO.getPageNum(),
                    queryDTO.getPageSize(),
                    queryDTO.getTagType(),
                    queryDTO.getTagName(),
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("分页查询标签字典列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询标签树型结构
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param queryDTO 查询参数
     * @return 标签树型结构
     */
    @Operation(summary = "查询标签树型结构", description = "查询标签树型结构，支持按类型筛选")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": [{\"id\": 9, \"tagType\": \"item\", \"tagCode\": \"item_category\", \"tagName\": \"商品品类\", \"children\": []}]}"))),
            @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"查询标签树型结构失败\", \"data\": null}")))
    })
    @GetMapping("/tree")
    public HttpResponseEntity<?> getTagTree(HttpServletRequest request,
                                            HttpServletResponse response,
                                            @ModelAttribute TagTreeQueryDTO queryDTO) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // 转换为BO
            TagTreeQueryBo queryBo = new TagTreeQueryBo();
            BeanUtils.copyProperties(queryDTO, queryBo);
            queryBo.setIp(clientIp);

            List<TagTreeVo> tagTree = tagDictionaryService.getTagTree(queryBo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(tagTree);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询标签树型结构失败，查询参数：{}，IP：{}，错误信息：{}",
                    queryDTO,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询标签树型结构失败：" + e.getMessage());
        }
    }

    /**
     * 根据类型查询所有标签
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param tagType 标签类型
     * @return 标签列表
     */
    @Operation(summary = "根据类型查询所有标签", description = "根据类型查询所有启用状态的标签")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": []}"))),
            @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"根据类型查询标签失败\", \"data\": null}")))
    })
    @GetMapping("/type/{tagType}")
    public HttpResponseEntity<?> getTagsByType(HttpServletRequest request,
                                               HttpServletResponse response,
                                               @PathVariable String tagType) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            List<TagDictionary> tags = tagDictionaryService.getTagsByType(tagType);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(tags);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据类型查询标签失败，类型：{}，IP：{}，错误信息：{}",
                    tagType,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("根据类型查询标签失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询标签
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param tagId 标签ID
     * @return 标签信息
     */
    @Operation(summary = "根据ID查询标签", description = "根据ID查询标签信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {}}"))),
            @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"根据ID查询标签失败\", \"data\": null}")))
    })
    @GetMapping("/{tagId}")
    public HttpResponseEntity<?> getTagById(HttpServletRequest request,
                                            HttpServletResponse response,
                                            @PathVariable Long tagId) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            TagDictionary tag = tagDictionaryService.getTagById(tagId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(tag);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据ID查询标签失败，标签ID：{}，IP：{}，错误信息：{}",
                    tagId,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("根据ID查询标签失败：" + e.getMessage());
        }
    }

    /**
     * 新增标签
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param tagDictionary 标签信息
     * @return 新增结果
     */
    @Operation(summary = "新增标签", description = "新增标签信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "新增成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "新增失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"新增标签失败\", \"data\": null}")))
    })
    @PostMapping("/add")
    public HttpResponseEntity<?> addTag(HttpServletRequest request,
                                        HttpServletResponse response,
                                        @Validated @RequestBody TagDictionary tagDictionary) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            boolean result = tagDictionaryService.addTag(tagDictionary);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(result);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("新增标签失败，标签信息：{}，IP：{}，错误信息：{}",
                    tagDictionary,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("新增标签失败：" + e.getMessage());
        }
    }

    /**
     * 修改标签
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param tagDictionary 标签信息
     * @return 修改结果
     */
    @Operation(summary = "修改标签", description = "修改标签信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "修改失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"修改标签失败\", \"data\": null}")))
    })
    @PostMapping("/update")
    public HttpResponseEntity<?> updateTag(HttpServletRequest request,
                                           HttpServletResponse response,
                                           @Validated @RequestBody TagDictionary tagDictionary) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            boolean result = tagDictionaryService.updateTag(tagDictionary);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(result);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("修改标签失败，标签信息：{}，IP：{}，错误信息：{}",
                    tagDictionary,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("修改标签失败：" + e.getMessage());
        }
    }

    /**
     * 删除标签
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param tagId 标签ID
     * @return 删除结果
     */
    @Operation(summary = "删除标签", description = "删除标签信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "删除失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"删除标签失败\", \"data\": null}")))
    })
    @PostMapping("/delete/{tagId}")
    public HttpResponseEntity<?> deleteTag(HttpServletRequest request,
                                           HttpServletResponse response,
                                           @PathVariable Long tagId) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            boolean result = tagDictionaryService.deleteTag(tagId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(result);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除标签失败，标签ID：{}，IP：{}，错误信息：{}",
                    tagId,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("删除标签失败：" + e.getMessage());
        }
    }


}