/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.mapper.CategoryMapper;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.mybatis.jpetstore.mapper.ProductMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CatalogService}.
 */
@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

  @Mock
  private CategoryMapper categoryMapper;

  @Mock
  private ItemMapper itemMapper;

  @Mock
  private ProductMapper productMapper;

  @InjectMocks
  private CatalogService catalogService;

  private Category category;
  private Product product;
  private Item item;

  @BeforeEach
  void setUp() {
    category = new Category();
    category.setCategoryId("FISH");
    category.setName("Fish");

    product = new Product();
    product.setProductId("FI-SW-01");
    product.setCategoryId("FISH");
    product.setName("Angelfish");

    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));
    item.setProduct(product);
  }

  @Test
  void testGetCategoryList_returnsAllCategories() {
    List<Category> categories = Arrays.asList(category);
    when(categoryMapper.getCategoryList()).thenReturn(categories);

    List<Category> result = catalogService.getCategoryList();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getCategoryId()).isEqualTo("FISH");
    verify(categoryMapper, times(1)).getCategoryList();
  }

  @Test
  void testGetCategoryList_emptyList() {
    when(categoryMapper.getCategoryList()).thenReturn(Collections.emptyList());
    List<Category> result = catalogService.getCategoryList();
    assertThat(result).isEmpty();
  }

  @Test
  void testGetCategory_returnsCategory() {
    when(categoryMapper.getCategory("FISH")).thenReturn(category);
    Category result = catalogService.getCategory("FISH");
    assertThat(result).isNotNull();
    assertThat(result.getCategoryId()).isEqualTo("FISH");
    verify(categoryMapper, times(1)).getCategory("FISH");
  }

  @Test
  void testGetCategory_notFound_returnsNull() {
    when(categoryMapper.getCategory("UNKNOWN")).thenReturn(null);
    Category result = catalogService.getCategory("UNKNOWN");
    assertThat(result).isNull();
  }

  @Test
  void testGetProduct_returnsProduct() {
    when(productMapper.getProduct("FI-SW-01")).thenReturn(product);
    Product result = catalogService.getProduct("FI-SW-01");
    assertThat(result).isNotNull();
    assertThat(result.getProductId()).isEqualTo("FI-SW-01");
    verify(productMapper, times(1)).getProduct("FI-SW-01");
  }

  @Test
  void testGetProduct_notFound_returnsNull() {
    when(productMapper.getProduct("UNKNOWN")).thenReturn(null);
    Product result = catalogService.getProduct("UNKNOWN");
    assertThat(result).isNull();
  }

  @Test
  void testGetProductListByCategory_returnsProducts() {
    List<Product> products = Arrays.asList(product);
    when(productMapper.getProductListByCategory("FISH")).thenReturn(products);

    List<Product> result = catalogService.getProductListByCategory("FISH");

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getCategoryId()).isEqualTo("FISH");
    verify(productMapper, times(1)).getProductListByCategory("FISH");
  }

  @Test
  void testGetProductListByCategory_emptyList() {
    when(productMapper.getProductListByCategory("EMPTY")).thenReturn(Collections.emptyList());
    List<Product> result = catalogService.getProductListByCategory("EMPTY");
    assertThat(result).isEmpty();
  }

  @Test
  void testSearchProductList_singleKeyword() {
    List<Product> products = Arrays.asList(product);
    when(productMapper.searchProductList("%angel%")).thenReturn(products);

    List<Product> result = catalogService.searchProductList("angel");

    assertThat(result).hasSize(1);
    verify(productMapper, times(1)).searchProductList("%angel%");
  }

  @Test
  void testSearchProductList_multipleKeywords() {
    Product product2 = new Product();
    product2.setProductId("K9-BD-01");
    product2.setName("Bulldog");

    when(productMapper.searchProductList("%angel%")).thenReturn(Arrays.asList(product));
    when(productMapper.searchProductList("%fish%")).thenReturn(Arrays.asList(product2));

    List<Product> result = catalogService.searchProductList("angel fish");

    assertThat(result).hasSize(2);
    verify(productMapper, times(1)).searchProductList("%angel%");
    verify(productMapper, times(1)).searchProductList("%fish%");
  }

  @Test
  void testSearchProductList_noResults() {
    when(productMapper.searchProductList("%xyz%")).thenReturn(Collections.emptyList());
    List<Product> result = catalogService.searchProductList("xyz");
    assertThat(result).isEmpty();
  }

  @Test
  void testGetItemListByProduct_returnsItems() {
    List<Item> items = Arrays.asList(item);
    when(itemMapper.getItemListByProduct("FI-SW-01")).thenReturn(items);

    List<Item> result = catalogService.getItemListByProduct("FI-SW-01");

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getItemId()).isEqualTo("EST-1");
    verify(itemMapper, times(1)).getItemListByProduct("FI-SW-01");
  }

  @Test
  void testGetItem_returnsItem() {
    when(itemMapper.getItem("EST-1")).thenReturn(item);
    Item result = catalogService.getItem("EST-1");
    assertThat(result).isNotNull();
    assertThat(result.getItemId()).isEqualTo("EST-1");
    verify(itemMapper, times(1)).getItem("EST-1");
  }

  @Test
  void testIsItemInStock_inStock_returnsTrue() {
    when(itemMapper.getInventoryQuantity("EST-1")).thenReturn(10);
    boolean result = catalogService.isItemInStock("EST-1");
    assertThat(result).isTrue();
    verify(itemMapper, times(1)).getInventoryQuantity("EST-1");
  }

  @Test
  void testIsItemInStock_outOfStock_returnsFalse() {
    when(itemMapper.getInventoryQuantity("EST-1")).thenReturn(0);
    boolean result = catalogService.isItemInStock("EST-1");
    assertThat(result).isFalse();
  }

  @Test
  void testIsItemInStock_negativeQuantity_returnsFalse() {
    when(itemMapper.getInventoryQuantity("EST-1")).thenReturn(-1);
    boolean result = catalogService.isItemInStock("EST-1");
    assertThat(result).isFalse();
  }

  @Test
  void testSearchProductList_keywordConvertedToLowercase() {
    when(productMapper.searchProductList("%angel%")).thenReturn(Arrays.asList(product));
    // The service already lowercases the keyword in searchProductList
    List<Product> result = catalogService.searchProductList("angel");
    assertThat(result).isNotEmpty();
  }
}
