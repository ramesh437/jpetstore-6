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
package org.mybatis.jpetstore.web.controllers;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CatalogController}.
 */
@ExtendWith(MockitoExtension.class)
class CatalogControllerTest {

  @Mock
  private CatalogService catalogService;

  @Mock
  private Model model;

  @InjectMocks
  private CatalogController catalogController;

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
  void testViewMain_returnsCatalogMainView() {
    String view = catalogController.viewMain();
    assertThat(view).isEqualTo("catalog/Main");
  }

  @Test
  void testViewCategory_withCategoryId_addsAttributesAndReturnsView() {
    List<Product> products = Arrays.asList(product);
    when(catalogService.getProductListByCategory("FISH")).thenReturn(products);
    when(catalogService.getCategory("FISH")).thenReturn(category);

    String view = catalogController.viewCategory("FISH", model);

    assertThat(view).isEqualTo("catalog/Category");
    verify(model).addAttribute("productList", products);
    verify(model).addAttribute("category", category);
  }

  @Test
  void testViewCategory_withNullCategoryId_returnsViewWithoutAttributes() {
    String view = catalogController.viewCategory(null, model);
    assertThat(view).isEqualTo("catalog/Category");
    verify(catalogService, never()).getProductListByCategory(anyString());
    verify(catalogService, never()).getCategory(anyString());
  }

  @Test
  void testViewProduct_withProductId_addsAttributesAndReturnsView() {
    List<Item> items = Arrays.asList(item);
    when(catalogService.getItemListByProduct("FI-SW-01")).thenReturn(items);
    when(catalogService.getProduct("FI-SW-01")).thenReturn(product);

    String view = catalogController.viewProduct("FI-SW-01", model);

    assertThat(view).isEqualTo("catalog/Product");
    verify(model).addAttribute("itemList", items);
    verify(model).addAttribute("product", product);
  }

  @Test
  void testViewProduct_withNullProductId_returnsViewWithoutAttributes() {
    String view = catalogController.viewProduct(null, model);
    assertThat(view).isEqualTo("catalog/Product");
    verify(catalogService, never()).getItemListByProduct(anyString());
    verify(catalogService, never()).getProduct(anyString());
  }

  @Test
  void testViewItem_addsItemAndProductToModel() {
    when(catalogService.getItem("EST-1")).thenReturn(item);

    String view = catalogController.viewItem("EST-1", model);

    assertThat(view).isEqualTo("catalog/Item");
    verify(model).addAttribute("item", item);
    verify(model).addAttribute("product", product);
  }

  @Test
  void testSearchProducts_withKeyword_returnsSearchResultsView() {
    List<Product> products = Arrays.asList(product);
    when(catalogService.searchProductList("angel")).thenReturn(products);

    String view = catalogController.searchProducts("angel", model);

    assertThat(view).isEqualTo("catalog/SearchProducts");
    verify(model).addAttribute("productList", products);
  }

  @Test
  void testSearchProducts_withNullKeyword_returnsErrorView() {
    String view = catalogController.searchProducts(null, model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testSearchProducts_withEmptyKeyword_returnsErrorView() {
    String view = catalogController.searchProducts("", model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testSearchProducts_withMultipleKeywords_callsService() {
    when(catalogService.searchProductList("angel fish")).thenReturn(Arrays.asList(product));
    String view = catalogController.searchProducts("angel fish", model);
    assertThat(view).isEqualTo("catalog/SearchProducts");
  }
}
