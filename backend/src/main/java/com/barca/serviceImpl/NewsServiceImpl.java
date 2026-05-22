package com.barca.serviceImpl;

import com.barca.dto.OfficialNewsDTO;
import com.barca.service.NewsService;
import com.barca.utils.Result;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

@Service
public class NewsServiceImpl implements NewsService {

    private static final Logger log = LoggerFactory.getLogger(NewsServiceImpl.class);
    private static final String CHINESE_NEWS_LIST_URL = "https://www.fcbarcelona.cn/";
    private static final String CHINESE_BASE_URL = "https://www.fcbarcelona.cn";
    private static final String ENGLISH_NEWS_LIST_URL = "https://www.fcbarcelona.com/en/news";
    private static final String ENGLISH_BASE_URL = "https://www.fcbarcelona.com";
    private static final String CHINESE_SOURCE = "FC Barcelona \u4e2d\u6587\u5b98\u7f51";
    private static final String ENGLISH_SOURCE = "FC Barcelona Official";
    private static final String DEFAULT_CHINESE_CATEGORY = "官方新闻";
    private static final String DEFAULT_ENGLISH_CATEGORY = "Official News";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);
    private static final Pattern CHINESE_ARTICLE_PATH = Pattern.compile("^https://www\\.fcbarcelona\\.cn/news/\\d+/?$");
    private static final Pattern ENGLISH_ARTICLE_PATH = Pattern.compile("^https://www\\.fcbarcelona\\.com/en/news/\\d+/.+");
    private static final Pattern TIME_TEXT = Pattern.compile(".*(\\d{4}\\s*年\\s*\\d{1,2}\\s*月\\s*\\d{1,2}\\s*日|\\d{1,2}\\s+[A-Za-z]{3}\\s+\\d{2}|\\d+\\s*(天前|小时前|分钟前|hrs?|mins?)\\s*ago?).*");
    private static final Pattern GARBLED_TEXT = Pattern.compile(".*[瀹鏂伴椈绔涓骞鏈圽鏃澶灏鍓峾].*");

    private final Supplier<String> htmlFetcher;
    private final Function<String, String> detailHtmlFetcher;
    private List<OfficialNewsDTO> cachedNews = List.of();
    private Instant cachedAt;
    private final Map<String, CachedDetail> detailCache = new HashMap<>();

    public NewsServiceImpl() {
        this(NewsServiceImpl::fetchOfficialNewsListHtml, NewsServiceImpl::fetchHtml);
    }

    public NewsServiceImpl(Supplier<String> htmlFetcher) {
        this(htmlFetcher, NewsServiceImpl::fetchHtml);
    }

    public NewsServiceImpl(Supplier<String> htmlFetcher, Function<String, String> detailHtmlFetcher) {
        this.htmlFetcher = htmlFetcher;
        this.detailHtmlFetcher = detailHtmlFetcher;
    }

    @Override
    public synchronized Result<List<OfficialNewsDTO>> listOfficial() {
        if (isCacheValid()) {
            return Result.success(new ArrayList<>(cachedNews));
        }

        try {
            List<OfficialNewsDTO> newsList = parseList(htmlFetcher.get(), CHINESE_BASE_URL, CHINESE_ARTICLE_PATH, CHINESE_SOURCE);
            cachedNews = List.copyOf(newsList);
            cachedAt = Instant.now();
            return Result.success(new ArrayList<>(cachedNews));
        } catch (RuntimeException ex) {
            return Result.success(List.of());
        }
    }

    @Override
    public synchronized Result<OfficialNewsDTO> getOfficialDetail(String url) {
        String normalizedUrl = normalizeAllowedUrl(url);
        if (isBlank(normalizedUrl)) {
            return Result.success(emptyDetail(url));
        }

        CachedDetail cachedDetail = detailCache.get(normalizedUrl);
        if (cachedDetail != null && Instant.now().isBefore(cachedDetail.cachedAt().plus(CACHE_TTL))) {
            return Result.success(copyDetail(cachedDetail.detail()));
        }

        try {
            OfficialNewsDTO detail = parseDetail(detailHtmlFetcher.apply(normalizedUrl), normalizedUrl);
            detailCache.put(normalizedUrl, new CachedDetail(copyDetail(detail), Instant.now()));
            return Result.success(detail);
        } catch (RuntimeException ex) {
            return Result.success(emptyDetail(normalizedUrl));
        }
    }

    private boolean isCacheValid() {
        return cachedAt != null && Instant.now().isBefore(cachedAt.plus(CACHE_TTL));
    }

    private static String fetchOfficialNewsListHtml() {
        try {
            return fetchHtml(CHINESE_NEWS_LIST_URL);
        } catch (RuntimeException ex) {
            return fetchHtml(ENGLISH_NEWS_LIST_URL);
        }
    }

    private List<OfficialNewsDTO> parseList(String html, String baseUrl, Pattern articlePattern, String source) {
        Document document = Jsoup.parse(html, baseUrl);
        Elements links = document.select("a[href]");
        List<OfficialNewsDTO> result = new ArrayList<>();
        Set<String> seenUrls = new LinkedHashSet<>();

        for (Element link : links) {
            String url = link.absUrl("href");
            if (!articlePattern.matcher(url).matches() || !seenUrls.add(url)) {
                continue;
            }

            String title = pickTitle(link);
            if (isBlank(title)) {
                continue;
            }

            OfficialNewsDTO dto = new OfficialNewsDTO();
            dto.setTitle(title);
            dto.setCategory(safeCategory(pickCategory(link, title, source), source));
            dto.setPublishTimeText(pickPublishTime(link));
            dto.setDateText(dto.getPublishTimeText());
            dto.setContentParagraphs(List.of());
            dto.setCoverImageUrl(firstImageUrl(link, baseUrl));
            dto.setImageUrls(List.of());
            dto.setUrl(url);
            dto.setSource(source);
            log.info("Official news list image parsed: title={}, coverImageUrl={}", title, dto.getCoverImageUrl());
            result.add(dto);

            if (result.size() >= 6) {
                break;
            }
        }

        if (result.isEmpty() && CHINESE_BASE_URL.equals(baseUrl)) {
            try {
                return parseList(fetchHtml(ENGLISH_NEWS_LIST_URL), ENGLISH_BASE_URL, ENGLISH_ARTICLE_PATH, ENGLISH_SOURCE);
            } catch (RuntimeException ignored) {
                return List.of();
            }
        }
        return result;
    }

    private OfficialNewsDTO parseDetail(String html, String url) {
        boolean chinese = url.startsWith(CHINESE_BASE_URL);
        Document document = Jsoup.parse(html, chinese ? CHINESE_BASE_URL : ENGLISH_BASE_URL);
        document.select("script, style, noscript, iframe, nav, footer, header").remove();

        OfficialNewsDTO dto = new OfficialNewsDTO();
        dto.setTitle(firstText(document, ".news-detail-title", "h1", "[class*=title]", "[class*=Title]"));
        dto.setCategory(safeCategory(firstText(document, ".news-detaill-tag", ".news-detail-tag", "[class*=category]", "[class*=tag]"), chinese ? CHINESE_SOURCE : ENGLISH_SOURCE));
        dto.setPublishTimeText(pickDetailPublishTime(document));
        dto.setDateText(dto.getPublishTimeText());
        dto.setContentParagraphs(pickContentParagraphs(document));
        String imageBaseUrl = chinese ? CHINESE_BASE_URL : ENGLISH_BASE_URL;
        String coverImageUrl = pickCoverImageUrl(document, imageBaseUrl);
        List<String> imageUrls = pickImageUrls(document, imageBaseUrl, coverImageUrl);
        dto.setCoverImageUrl(coverImageUrl);
        dto.setImageUrls(imageUrls);
        dto.setUrl(url);
        dto.setSource(chinese ? CHINESE_SOURCE : ENGLISH_SOURCE);
        log.info("Official news detail images parsed: url={}, coverImageUrl={}, imageUrls={}", url, dto.getCoverImageUrl(), imageUrls);
        return dto;
    }

    private String pickTitle(Element link) {
        String[] selectors = {".banner-title", ".news-title", "h1", "h2", "h3", "h4", "[class*=title]", "[class*=Title]"};
        for (String selector : selectors) {
            Element element = link.selectFirst(selector);
            if (element != null && !isBlank(element.text())) {
                return clean(element.text());
            }
        }
        return clean(link.attr("aria-label"));
    }

    private String pickCategory(Element link, String title, String source) {
        for (Element element : link.select(".news-tag, [class*=tag], [class*=category], span, small, div")) {
            String text = clean(element.ownText());
            if (isMetadataCandidate(text) && !text.equals(title) && !TIME_TEXT.matcher(text).matches()) {
                return text;
            }
        }
        return defaultCategory(source);
    }

    private String pickPublishTime(Element link) {
        Element time = link.selectFirst("time");
        if (time != null) {
            String datetime = clean(time.attr("datetime"));
            return !isBlank(datetime) ? datetime : clean(time.text());
        }
        for (Element element : link.select(".news-time, [class*=time], [class*=date], span, small, div")) {
            String text = clean(element.ownText());
            if (TIME_TEXT.matcher(text).matches()) {
                return text;
            }
        }
        return "";
    }

    private String pickDetailPublishTime(Document document) {
        Element date = document.selectFirst(".news-detaill-date, .news-detail-date, time, [class*=date], [class*=time]");
        if (date == null) {
            return "";
        }
        if ("time".equalsIgnoreCase(date.tagName()) && !isBlank(date.attr("datetime"))) {
            return clean(date.attr("datetime"));
        }
        if (date.childrenSize() > 0) {
            return clean(String.join(" ", date.children().eachText()));
        }
        return clean(date.text());
    }

    private List<String> pickContentParagraphs(Document document) {
        String[] containers = {
                ".news-detaill-fulltext",
                ".news-detail-fulltext",
                ".article-content",
                "[class*=ArticleContent]",
                "article",
                "main"
        };

        for (String selector : containers) {
            Element container = document.selectFirst(selector);
            List<String> paragraphs = extractParagraphs(container);
            if (!paragraphs.isEmpty()) {
                return paragraphs;
            }
        }
        return List.of();
    }

    private String pickCoverImageUrl(Document document, String baseUrl) {
        String ogImage = normalizeImageUrl(metaContent(document, "meta[property=og:image]"), baseUrl);
        if (isAllowedImageUrl(ogImage)) {
            return ogImage;
        }
        String twitterImage = normalizeImageUrl(metaContent(document, "meta[name=twitter:image]"), baseUrl);
        if (isAllowedImageUrl(twitterImage)) {
            return twitterImage;
        }
        return firstImageUrl(document, baseUrl);
    }

    private List<String> pickImageUrls(Document document, String baseUrl, String coverImageUrl) {
        Set<String> urls = new LinkedHashSet<>();

        String[] containers = {
                ".news-detaill-fulltext",
                ".news-detail-fulltext",
                ".article-content",
                "[class*=ArticleContent]",
                "article",
                "main",
                ".article",
                ".news"
        };
        for (String selector : containers) {
            for (Element image : document.select(selector + " img")) {
                addImageUrls(urls, image, baseUrl);
            }
        }
        urls.remove(coverImageUrl);
        return new ArrayList<>(urls);
    }

    private String firstImageUrl(Element container, String baseUrl) {
        if (container == null) {
            return "";
        }
        for (Element image : container.select("img")) {
            String imageUrl = firstAllowedImageCandidate(image, baseUrl);
            if (!isBlank(imageUrl)) {
                return imageUrl;
            }
        }
        return "";
    }

    private String metaContent(Document document, String selector) {
        Element meta = document.selectFirst(selector);
        return meta == null ? "" : meta.attr("content");
    }

    private void addImageUrls(Set<String> urls, Element image, String baseUrl) {
        for (String rawUrl : imageCandidates(image)) {
            String imageUrl = normalizeImageUrl(rawUrl, baseUrl);
            if (isAllowedImageUrl(imageUrl)) {
                urls.add(imageUrl);
            }
        }
    }

    private String firstAllowedImageCandidate(Element image, String baseUrl) {
        for (String rawUrl : imageCandidates(image)) {
            String imageUrl = normalizeImageUrl(rawUrl, baseUrl);
            if (isAllowedImageUrl(imageUrl)) {
                return imageUrl;
            }
        }
        return "";
    }

    private List<String> imageCandidates(Element image) {
        if (image == null || isTinyImage(image)) {
            return List.of();
        }
        List<String> candidates = new ArrayList<>();
        String[] attrs = {"src", "data-src", "data-original", "data-lazy", "data-url"};
        for (String attr : attrs) {
            String value = clean(image.attr(attr));
            if (!isBlank(value)) {
                candidates.add(value);
            }
        }
        String srcset = pickLargestSrcset(image.attr("srcset"));
        if (!isBlank(srcset)) {
            candidates.add(srcset);
        }
        String dataSrcset = pickLargestSrcset(image.attr("data-srcset"));
        if (!isBlank(dataSrcset)) {
            candidates.add(dataSrcset);
        }
        return candidates;
    }

    private String pickLargestSrcset(String srcset) {
        if (isBlank(srcset)) {
            return "";
        }
        String bestUrl = "";
        int bestScore = -1;
        for (String candidate : srcset.split(",")) {
            String[] parts = clean(candidate).split("\\s+");
            if (parts.length == 0 || isBlank(parts[0])) {
                continue;
            }
            int score = 0;
            if (parts.length > 1) {
                String descriptor = parts[1].toLowerCase();
                try {
                    if (descriptor.endsWith("w") || descriptor.endsWith("x")) {
                        score = (int) (Double.parseDouble(descriptor.substring(0, descriptor.length() - 1)) * (descriptor.endsWith("x") ? 1000 : 1));
                    }
                } catch (NumberFormatException ignored) {
                    score = 0;
                }
            }
            if (score >= bestScore) {
                bestScore = score;
                bestUrl = parts[0];
            }
        }
        return bestUrl;
    }

    private String normalizeImageUrl(String rawUrl, String baseUrl) {
        String value = clean(rawUrl);
        if (isBlank(value)) {
            return "";
        }
        if (value.startsWith("//")) {
            return "https:" + value;
        }
        if (value.startsWith("/")) {
            return baseUrl + value;
        }
        if (value.startsWith("http://") || value.startsWith("https://")) {
            return value;
        }
        if (!isBlank(baseUrl)) {
            return baseUrl + "/" + value.replaceFirst("^/+", "");
        }
        return value;
    }

    private boolean isAllowedImageUrl(String imageUrl) {
        if (isBlank(imageUrl)) {
            return false;
        }
        String lower = imageUrl.toLowerCase();
        return !lower.startsWith("data:")
                && !lower.startsWith("javascript:")
                && !lower.contains("base64,")
                && !lower.endsWith(".svg")
                && !lower.contains("/style/image/")
                && !lower.contains("image-01")
                && !lower.contains("placeholder")
                && !lower.contains("sprite")
                && !lower.contains("/logo")
                && !lower.contains("logo.")
                && !lower.contains("icon")
                && !lower.contains("avatar");
    }

    private boolean isTinyImage(Element image) {
        int width = parsePositiveInt(image.attr("width"));
        int height = parsePositiveInt(image.attr("height"));
        return width > 0 && height > 0 && (width < 80 || height < 80 || width * height < 10000);
    }

    private int parsePositiveInt(String value) {
        if (isBlank(value)) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(value.replaceAll("[^0-9]", "")));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private List<String> extractParagraphs(Element container) {
        if (container == null) {
            return List.of();
        }
        List<String> paragraphs = new ArrayList<>();
        for (Element paragraph : container.select("p")) {
            String text = clean(paragraph.text());
            if (isContentParagraph(text)) {
                paragraphs.add(text);
            }
        }
        return paragraphs;
    }

    private boolean isContentParagraph(String text) {
        if (isBlank(text) || text.length() < 6) {
            return false;
        }
        String lower = text.toLowerCase();
        return !lower.contains("鐩稿叧鎺ㄨ崘")
                && !lower.contains("娴忚鍏ㄩ儴")
                && !lower.contains("鏌ョ湅鏇村")
                && !lower.contains("share")
                && !lower.contains("copyright")
                && !lower.contains("fc barcelona official website");
    }

    private String safeCategory(String category, String source) {
        String value = clean(category);
        if (isBlank(value) || GARBLED_TEXT.matcher(value).matches()) {
            return defaultCategory(source);
        }
        return value;
    }

    private String defaultCategory(String source) {
        return CHINESE_SOURCE.equals(source) ? DEFAULT_CHINESE_CATEGORY : DEFAULT_ENGLISH_CATEGORY;
    }

    private String firstText(Document document, String... selectors) {
        for (String selector : selectors) {
            Element element = document.selectFirst(selector);
            if (element != null && !isBlank(element.text())) {
                return clean(element.text());
            }
        }
        return "";
    }

    private boolean isMetadataCandidate(String text) {
        return !isBlank(text) && text.length() <= 40 && !text.contains(".") && !text.contains("http");
    }

    private String normalizeAllowedUrl(String value) {
        String url = clean(value);
        if (isBlank(url)) {
            return "";
        }
        if (CHINESE_ARTICLE_PATH.matcher(url).matches() || ENGLISH_ARTICLE_PATH.matcher(url).matches()) {
            return url;
        }
        return "";
    }

    private OfficialNewsDTO emptyDetail(String url) {
        OfficialNewsDTO dto = new OfficialNewsDTO();
        dto.setCategory(DEFAULT_CHINESE_CATEGORY);
        dto.setContentParagraphs(List.of());
        dto.setCoverImageUrl("");
        dto.setImageUrls(List.of());
        dto.setUrl(clean(url));
        dto.setSource(CHINESE_SOURCE);
        return dto;
    }

    private OfficialNewsDTO copyDetail(OfficialNewsDTO original) {
        OfficialNewsDTO copy = new OfficialNewsDTO();
        copy.setTitle(original.getTitle());
        copy.setCategory(original.getCategory());
        copy.setPublishTimeText(original.getPublishTimeText());
        copy.setDateText(original.getDateText());
        copy.setContentParagraphs(new ArrayList<>(original.getContentParagraphs()));
        copy.setCoverImageUrl(original.getCoverImageUrl());
        copy.setImageUrls(new ArrayList<>(original.getImageUrls()));
        copy.setUrl(original.getUrl());
        copy.setSource(original.getSource());
        return copy;
    }

    private String clean(String value) {
        return value == null ? "" : value.replace('\u00a0', ' ').replaceAll("\\s+", " ").trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String fetchHtml(String url) {
        try {
            byte[] body = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) BarcaForumCourseProject/1.0")
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .header("Accept-Charset", "UTF-8")
                    .timeout((int) Duration.ofSeconds(10).toMillis())
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .execute()
                    .bodyAsBytes();
            return new String(body, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private record CachedDetail(OfficialNewsDTO detail, Instant cachedAt) {
    }
}
