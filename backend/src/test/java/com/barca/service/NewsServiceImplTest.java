package com.barca.service;

import com.barca.dto.OfficialNewsDTO;
import com.barca.serviceImpl.NewsServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewsServiceImplTest {

    @Test
    void listOfficialParsesOnlyNewsListMetadataAndCoverImage() {
        String html = """
                <html>
                  <body>
                    <a href="/news/1946">
                      <h3>Barca win at home</h3>
                      <img src="/images/list-cover.jpg" width="640" height="360" />
                      <span>First Team</span>
                      <time>21 May 26</time>
                      <p>This summary must not be copied into DTO.</p>
                    </a>
                  </body>
                </html>
                """;
        NewsService newsService = new NewsServiceImpl(() -> html);

        Result<List<OfficialNewsDTO>> result = newsService.listOfficial();

        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        OfficialNewsDTO news = result.getData().get(0);
        assertEquals("Barca win at home", news.getTitle());
        assertEquals("First Team", news.getCategory());
        assertEquals("21 May 26", news.getPublishTimeText());
        assertEquals("https://www.fcbarcelona.cn/news/1946", news.getUrl());
        assertEquals("FC Barcelona 中文官网", news.getSource());
        assertEquals("https://www.fcbarcelona.cn/images/list-cover.jpg", news.getCoverImageUrl());
        assertEquals(List.of(), news.getContentParagraphs());
        assertEquals(List.of(), news.getImageUrls());
    }

    @Test
    void listOfficialReturnsEmptyListWhenFetchFails() {
        NewsService newsService = new NewsServiceImpl(() -> {
            throw new IllegalStateException("network unavailable");
        });

        Result<List<OfficialNewsDTO>> result = newsService.listOfficial();

        assertEquals(200, result.getCode());
        assertEquals(0, result.getData().size());
    }

    @Test
    void listOfficialReplacesBlankOrGarbledCategoryWithOfficialNews() {
        String html = """
                <html>
                  <body>
                    <a href="/news/1946">
                      <h3>Barca win at home</h3>
                      <span>瀹樻柟鏂伴椈</span>
                    </a>
                    <a href="/news/1947">
                      <h3>Second news</h3>
                    </a>
                  </body>
                </html>
                """;
        NewsService newsService = new NewsServiceImpl(() -> html);

        Result<List<OfficialNewsDTO>> result = newsService.listOfficial();

        assertEquals(200, result.getCode());
        assertEquals(2, result.getData().size());
        assertEquals("官方新闻", result.getData().get(0).getCategory());
        assertEquals("官方新闻", result.getData().get(1).getCategory());
    }

    @Test
    void detailParsesChineseTitleMetadataParagraphsCoverAndBodyImages() {
        String html = """
                <html>
                  <head>
                    <meta property="og:image" content="//cdn.fcbarcelona.cn/cover.jpg" />
                    <meta name="twitter:image" content="/fallback-twitter.jpg" />
                  </head>
                  <body>
                    <div class="news-detail-title">Chinese title</div>
                    <div class="news-detaill-date"><span class="year">2026</span><span>5-18</span></div>
                    <div class="news-detaill-tag">First Team</div>
                    <div class="news-detaill-fulltext">
                      <p><img src="/x.jpg" width="900" height="500" /></p>
                      <p><strong>First Chinese paragraph</strong></p>
                      <p>Second paragraph <a href="/news">link text</a></p>
                      <img data-src="/lazy.jpg" width="1000" height="560" />
                      <img data-original="/logo.svg" width="1200" height="600" />
                      <img src="data:image/png;base64,abc" width="1200" height="600" />
                      <img src="/tiny.jpg" width="20" height="20" />
                      <img src="/icon-player.png" width="900" height="500" />
                      <img srcset="/small.jpg 320w, /large.jpg 1200w" />
                      <img src="" data-src="/from-data-src.jpg" width="900" height="500" />
                      <img src="/x.jpg" width="900" height="500" />
                    </div>
                    <div class="related-news"><p>Related recommendation should not be content</p></div>
                  </body>
                </html>
                """;
        NewsService newsService = new NewsServiceImpl(() -> "", url -> html);

        Result<OfficialNewsDTO> result = newsService.getOfficialDetail("https://www.fcbarcelona.cn/news/1946");

        assertEquals(200, result.getCode());
        OfficialNewsDTO detail = result.getData();
        assertEquals("Chinese title", detail.getTitle());
        assertEquals("First Team", detail.getCategory());
        assertEquals("2026 5-18", detail.getPublishTimeText());
        assertEquals("https://www.fcbarcelona.cn/news/1946", detail.getUrl());
        assertEquals("FC Barcelona 中文官网", detail.getSource());
        assertEquals(List.of("First Chinese paragraph", "Second paragraph link text"), detail.getContentParagraphs());
        assertEquals("https://cdn.fcbarcelona.cn/cover.jpg", detail.getCoverImageUrl());
        assertEquals(
                List.of(
                        "https://www.fcbarcelona.cn/x.jpg",
                        "https://www.fcbarcelona.cn/lazy.jpg",
                        "https://www.fcbarcelona.cn/large.jpg",
                        "https://www.fcbarcelona.cn/from-data-src.jpg"
                ),
                detail.getImageUrls()
        );
    }

    @Test
    void detailReplacesGarbledCategoryAndRemovesCoverFromExtraImages() {
        String html = """
                <html>
                  <head>
                    <meta property="og:image" content="/cover.jpg" />
                  </head>
                  <body>
                    <article>
                      <h1>Title</h1>
                      <div class="news-detail-tag">瀹樻柟鏂伴椈</div>
                      <p>Article paragraph</p>
                      <img src="/cover.jpg" width="900" height="500" />
                      <img src="/body.jpg" width="900" height="500" />
                    </article>
                  </body>
                </html>
                """;
        NewsService newsService = new NewsServiceImpl(() -> "", url -> html);

        Result<OfficialNewsDTO> result = newsService.getOfficialDetail("https://www.fcbarcelona.cn/news/1946");

        assertEquals("官方新闻", result.getData().getCategory());
        assertEquals("https://www.fcbarcelona.cn/cover.jpg", result.getData().getCoverImageUrl());
        assertEquals(List.of("https://www.fcbarcelona.cn/body.jpg"), result.getData().getImageUrls());
    }

    @Test
    void detailSkipsSiteStyleImageWhenPickingCover() {
        String html = """
                <html>
                  <head>
                    <meta property="og:image" content="/style/image/image-01.png" />
                  </head>
                  <body>
                    <main>
                      <h1>Title</h1>
                      <img src="/real-cover.jpg" width="900" height="500" />
                      <p>Article paragraph</p>
                    </main>
                  </body>
                </html>
                """;
        NewsService newsService = new NewsServiceImpl(() -> "", url -> html);

        Result<OfficialNewsDTO> result = newsService.getOfficialDetail("https://www.fcbarcelona.cn/news/1946");

        assertEquals("https://www.fcbarcelona.cn/real-cover.jpg", result.getData().getCoverImageUrl());
        assertEquals(List.of(), result.getData().getImageUrls());
    }

    @Test
    void detailRejectsUnsupportedDomainsWithoutThrowing() {
        NewsService newsService = new NewsServiceImpl(() -> "", url -> {
            throw new IllegalStateException("should not fetch");
        });

        Result<OfficialNewsDTO> result = newsService.getOfficialDetail("https://example.com/news/1");

        assertEquals(200, result.getCode());
        assertEquals("官方新闻", result.getData().getCategory());
        assertEquals(List.of(), result.getData().getContentParagraphs());
        assertEquals(List.of(), result.getData().getImageUrls());
    }
}
