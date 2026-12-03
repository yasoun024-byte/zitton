package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Article
import com.example.data.model.ArticleCategory
import com.example.data.model.Product
import com.example.data.repository.CatalogDataSource
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassBorderlessFieldColors
import com.example.ui.theme.liquidGlassFilterChipBorder
import com.example.ui.theme.liquidGlassFilterChipColors
import com.example.ui.viewmodel.AppUiState

@Composable
fun ArticlesScreen(
    uiState: AppUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (ArticleCategory) -> Unit,
    onAddProductToCart: (Product) -> Unit
) {
    var openArticle by remember { mutableStateOf<Article?>(null) }

    AnimatedContent(
        targetState = openArticle,
        transitionSpec = {
            val slideSpring = spring<androidx.compose.ui.unit.IntOffset>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
            if (targetState != null) {
                (fadeIn(tween(180)) + slideInHorizontally(slideSpring) { it / 8 }) togetherWith
                    fadeOut(tween(140))
            } else {
                fadeIn(tween(180)) togetherWith
                    (fadeOut(tween(150)) + slideOutHorizontally(slideSpring) { it / 8 })
            }
        },
        label = "articleReaderTransition"
    ) { activeArticle ->
        if (activeArticle != null) {
            ArticleReaderScreen(
                article = activeArticle,
                onBack = { openArticle = null },
                onAddRelatedProduct = onAddProductToCart
            )
        } else {
            val articles = remember(uiState.articles, uiState.selectedArticleCategory, uiState.articleSearchQuery) {
                uiState.filteredArticles
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidGlassIconOrb(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                size = 42.dp,
                                iconSize = 20.dp,
                                elevated = true
                            )
                            Text(
                                text = "مجلة الزيتون الجزائري",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "مقالات علمية وتراثية حول جودة زيت الزيتون، طرق العصر، وفوائده الصحية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(shape = RoundedCornerShape(18.dp))
                        ) {
                            OutlinedTextField(
                                value = uiState.articleSearchQuery,
                                onValueChange = onSearchChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("article_search_input"),
                                placeholder = { Text("ابحث في المقالات...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = liquidGlassBorderlessFieldColors()
                            )
                        }
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ArticleCategory.entries) { category ->
                            val chipIcon = when (category) {
                                ArticleCategory.ALL -> Icons.Default.AutoStories
                                ArticleCategory.QUALITY_GUIDE -> Icons.Default.Verified
                                ArticleCategory.HEALTH_NUTRITION -> Icons.Default.Favorite
                                ArticleCategory.ALGERIAN_HERITAGE -> Icons.Default.Eco
                                ArticleCategory.BEAUTY_CARE -> Icons.Default.Spa
                            }
                            val selected = uiState.selectedArticleCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onCategorySelect(category) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = chipIcon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(category.labelAr) },
                                colors = liquidGlassFilterChipColors(),
                                border = liquidGlassFilterChipBorder(selected)
                            )
                        }
                    }
                }

                if (articles.isNotEmpty()) {
                    val featured = articles.first()
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(214.dp)
                                .liquidBouncyClick { openArticle = featured }
                                .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
                                .testTag("featured_article_${featured.id}")
                        ) {
                            Image(
                                painter = painterResource(id = featured.imageResId),
                                contentDescription = featured.titleAr,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFF141C06).copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(
                                        text = "مقال مميز • ${featured.category.labelAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = featured.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${featured.authorName} • ${featured.readTimeMinutes} دقائق قراءة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    items(articles.drop(1), key = { it.id }, contentType = { "article_card" }) { article ->
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .animateItem()
                                .testTag("article_card_${article.id}"),
                            shape = RoundedCornerShape(22.dp),
                            onClick = { openArticle = article }
                        ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = article.imageResId),
                            contentDescription = article.titleAr,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = article.category.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = article.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = article.summaryAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${article.readTimeMinutes} د • ${article.publishedDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
    }
}

@Composable
fun ArticleReaderScreen(
    article: Article,
    onBack: () -> Unit,
    onAddRelatedProduct: (Product) -> Unit
) {
    BackHandler { onBack() }

    val relatedProducts = remember(article.id) {
        CatalogDataSource.products.filter { it.id in article.relatedProductIds }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
        ) {
            Image(
                painter = painterResource(id = article.imageResId),
                contentDescription = article.titleAr,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.40f),
                                Color.Transparent,
                                Color(0xFF141C06).copy(alpha = 0.45f)
                            )
                        )
                    )
            )
            LiquidGlassIconOrb(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "العودة للمقالات",
                size = 44.dp,
                iconSize = 20.dp,
                elevated = true,
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .testTag("article_back_button")
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Text(
                    text = "${article.category.labelAr} • ${article.readTimeMinutes} دقائق قراءة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Text(
                text = article.titleAr,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "${article.authorName} • ${article.publishedDate}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = article.summaryAr,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(14.dp)
                )
            }

            article.contentParagraphs.forEach { paragraph ->
                Text(
                    text = paragraph,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            LiquidGlassCard(
                shape = RoundedCornerShape(22.dp),
                elevated = true,
                accentTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "أهم الخلاصات والنصائح",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    article.keyTakeaways.forEach { point ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (relatedProducts.isNotEmpty()) {
                Text(
                    text = "منتجات موصى بها في هذا المقال",
                    style = MaterialTheme.typography.titleLarge
                )
                relatedProducts.forEach { prod ->
                    LiquidGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = prod.imageResId),
                                contentDescription = prod.nameAr,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.nameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${prod.priceDzd} د.ج • ${prod.originWilaya}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            FilledTonalButton(onClick = { onAddRelatedProduct(prod) }) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("أضف")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
