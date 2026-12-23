package com.tongxin.smartmall.service.search.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.domain.bo.search.ProductSearchBo;
import com.tongxin.smartmall.domain.converter.product.BoProductConverter;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.SearchQueryLog;
import com.tongxin.smartmall.domain.entity.SearchSynonym;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import com.tongxin.smartmall.domain.vo.search.ProductSearchItemVo;
import com.tongxin.smartmall.domain.vo.search.ProductSearchResultVo;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.searchMapper.SearchQueryLogRepository;
import com.tongxin.smartmall.mapper.searchMapper.SearchSynonymRepository;
import com.tongxin.smartmall.service.search.ProductSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchServiceImpl implements ProductSearchService {

	private static final byte SYNONYM_ENABLED = 1;
	private static final Pattern SAFE_KEYWORD = Pattern.compile("[^\\p{L}\\p{N}\\s\\-]+");

	private final ProductMapper productMapper;
	private final SearchSynonymRepository searchSynonymRepository;
	private final SearchQueryLogRepository searchQueryLogRepository;

	@Override
	public ProductSearchResultVo search(ProductSearchBo bo) {
		String raw = sanitize(bo.getKeyword());
		String expanded = expandKeyword(raw);
		bo.setExpandedKeyword(expanded);

		boolean useFulltext = StringUtils.hasText(expanded);
		String sortBy = resolveSort(bo.getSort(), useFulltext);

		Page<Product> page = new Page<>(bo.getPageNum(), bo.getPageSize());
		IPage<Product> productPage = productMapper.selectSearchProductPage(
				page, expanded, useFulltext,
				bo.getCategoryId(), bo.getBrand(),
				bo.getMinPrice(), bo.getMaxPrice(), sortBy);

		List<ProductSearchItemVo> items = new ArrayList<>();
		for (Product product : productPage.getRecords()) {
			ProductSearchItemVo item = toSearchItem(product, raw);
			items.add(item);
		}

		ProductSearchResultVo result = new ProductSearchResultVo();
		result.setRecords(items);
		result.setTotal(productPage.getTotal());
		result.setPages(productPage.getPages());
		result.setCurrent(productPage.getCurrent());
		result.setSize(productPage.getSize());
		result.setKeyword(raw);
		result.setExpandedKeyword(expanded);

		if (items.isEmpty() && useFulltext) {
			result.setRecommendations(loadHotRecommendations(8));
		}

		logSearch(bo, raw, expanded, (int) productPage.getTotal());
		return result;
	}

	@Override
	public List<String> suggest(String prefix, int limit) {
		String p = sanitize(prefix);
		if (!StringUtils.hasText(p)) {
			return searchQueryLogRepository.findHotPrefixKeywords("", Math.min(limit, 10));
		}
		Set<String> merged = new LinkedHashSet<>();
		merged.addAll(productMapper.selectProductNameSuggest(p, limit));
		if (merged.size() < limit) {
			merged.addAll(searchQueryLogRepository.findHotPrefixKeywords(p, limit - merged.size()));
		}
		return new ArrayList<>(merged);
	}

	@Override
	public String expandKeyword(String keyword) {
		if (!StringUtils.hasText(keyword)) {
			return keyword;
		}
		String term = keyword.trim();
		Set<String> tokens = new LinkedHashSet<>();
		tokens.add(term);
		List<SearchSynonym> synonyms = searchSynonymRepository.findByTermAndStatus(term, SYNONYM_ENABLED);
		for (SearchSynonym s : synonyms) {
			if (StringUtils.hasText(s.getSynonym())) {
				tokens.add(s.getSynonym().trim());
			}
		}
		return String.join(" ", tokens);
	}

	private List<ProductSearchItemVo> loadHotRecommendations(int limit) {
		List<Long> ids = productMapper.selectTopNSalesProducts(limit);
		List<ProductSearchItemVo> list = new ArrayList<>();
		for (Long id : ids) {
			Product p = productMapper.selectProductById(id);
			if (p != null) {
				list.add(toSearchItem(p, null));
			}
		}
		return list;
	}

	private ProductSearchItemVo toSearchItem(Product product, String highlightTerm) {
		List<ProductUserVo> vos = BoProductConverter.instance.entityToVoList(List.of(product));
		ProductSearchItemVo item = new ProductSearchItemVo();
		if (!vos.isEmpty()) {
			ProductUserVo base = vos.get(0);
			item.setId(base.getId());
			item.setName(base.getName());
			item.setDescription(base.getDescription());
			item.setPrice(base.getPrice());
			item.setOriginalPrice(base.getOriginalPrice());
			item.setCategoryName(base.getCategoryName());
			item.setBrand(base.getBrand());
			item.setMainImage(base.getMainImage());
		}
		if (StringUtils.hasText(highlightTerm) && StringUtils.hasText(item.getName())) {
			item.setHighlightName(highlightName(item.getName(), highlightTerm));
		} else {
			item.setHighlightName(item.getName());
		}
		return item;
	}

	private String highlightName(String name, String term) {
		if (!StringUtils.hasText(term)) {
			return name;
		}
		return name.replaceAll("(?i)(" + Pattern.quote(term) + ")", "<em>$1</em>");
	}

	private void logSearch(ProductSearchBo bo, String keyword, String expanded, int resultCount) {
		if (!StringUtils.hasText(keyword)) {
			return;
		}
		try {
			SearchQueryLog logEntry = new SearchQueryLog();
			logEntry.setUserId(bo.getUserId());
			logEntry.setKeyword(keyword);
			logEntry.setExpandedKeyword(expanded);
			logEntry.setResultCount(resultCount);
			logEntry.setClientIp(bo.getClientIp());
			logEntry.setCreateTime(LocalDateTime.now());
			searchQueryLogRepository.save(logEntry);
		} catch (Exception e) {
			log.warn("搜索日志写入失败: {}", e.getMessage());
		}
	}

	private String sanitize(String keyword) {
		if (!StringUtils.hasText(keyword)) {
			return null;
		}
		return SAFE_KEYWORD.matcher(keyword.trim()).replaceAll(" ").replaceAll("\\s+", " ").trim();
	}

	private String resolveSort(String sort, boolean hasKeyword) {
		if (!StringUtils.hasText(sort)) {
			return hasKeyword ? "relevance" : "newest";
		}
		return sort.toLowerCase(Locale.ROOT);
	}
}
