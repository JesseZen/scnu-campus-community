package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.common.constant.AvatarConstants;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

/**
 * 默认头像控制器。
 *
 * @author Jesse Zen
 */
@RestController
public class DefaultAvatarController {

    private static final String[] BACKGROUND_COLORS = {
            "#E53935", "#FB8C00", "#FDD835", "#43A047",
            "#00897B", "#1E88E5", "#3949AB", "#8E24AA"
    };

    @GetMapping(value = "/api/default-avatar", produces = "image/svg+xml")
    public ResponseEntity<String> accessDefaultAvatar(
            @RequestParam(value = "seed", required = false) String seed,
            @RequestParam(value = "name", required = false) String name) {
        String resolvedSeed = StringUtils.hasText(seed) ? seed.trim() : AvatarConstants.DEFAULT_USER_AVATAR_SEED;
        String resolvedName = StringUtils.hasText(name) ? name.trim() : AvatarConstants.DEFAULT_USER_AVATAR_NAME;
        String text = HtmlUtils.htmlEscape(extractDisplayCharacter(resolvedName));
        String backgroundColor = BACKGROUND_COLORS[Math.floorMod(resolvedSeed.hashCode(), BACKGROUND_COLORS.length)];
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="128" height="128" viewBox="0 0 128 128" role="img" aria-label="%s">
                  <circle cx="64" cy="64" r="64" fill="%s"/>
                  <text x="50%%" y="50%%" text-anchor="middle" dominant-baseline="central"
                        font-family="PingFang SC, Microsoft YaHei, Helvetica Neue, Arial, sans-serif"
                        font-size="56" font-weight="700" fill="#ffffff">%s</text>
                </svg>
                """.formatted(HtmlUtils.htmlEscape(resolvedName), backgroundColor, text);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/svg+xml"))
                .body(svg);
    }

    private String extractDisplayCharacter(String name) {
        String normalized = StringUtils.hasText(name) ? name.trim() : AvatarConstants.DEFAULT_USER_AVATAR_NAME;
        int codePoint = normalized.codePointAt(0);
        return new String(Character.toChars(codePoint));
    }
}
