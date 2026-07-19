CREATE TABLE articles (
    id SERIAL PRIMARY KEY,
    title TEXT,
    summary TEXT,
    image_url TEXT,
    page_url TEXT,
    response_time_ms BIGINT,
    crawl_time TIMESTAMP
);