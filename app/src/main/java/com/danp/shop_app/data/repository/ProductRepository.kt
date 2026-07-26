package com.danp.shop_app.data.repository

import com.danp.shop_app.data.database.ProductDao
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.data.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

interface ProductRepository {
    fun getProducts(): Flow<List<Product>>
    suspend fun getProductById(id: String): Product?
    fun getOffers(): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
}

class ProductRepositoryImpl(
    private val productDao: ProductDao,
    private val apiService: ApiService
) : ProductRepository {
    private val mockAdminId = "admin-uuid-1234"

    init {
        // Pre-populate default products locally if empty (ensures UI data on offline first startup)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (productDao.getProductsCount() == 0) {
                    productDao.insertProducts(
                        listOf(
                            Product(
                                id = "prod-1",
                                name = "Aceite de Oliva Extra Virgen (1L)",
                                description = "Aceite de oliva de extracción en frío, ideal para ensaladas y cocina gourmet. Origen ecológico.",
                                originalPrice = 14.99,
                                currentPrice = 11.99,
                                stock = 15,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-2",
                                name = "Aguacate Hass Premium (1kg)",
                                description = "Aguacates Hass frescos y maduros, cultivados localmente. Textura cremosa de excelente calidad.",
                                originalPrice = 6.99,
                                currentPrice = 4.99,
                                stock = 30,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-3",
                                name = "Pan Artesanal de Masa Madre (500g)",
                                description = "Pan horneado diariamente con levadura natural de masa madre, corteza crujiente y miga esponjosa.",
                                originalPrice = 3.50,
                                currentPrice = 3.50,
                                stock = 12,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-4",
                                name = "Queso Cheddar Madurado (250g)",
                                description = "Queso cheddar curado de leche de vaca, sabor intenso y textura firme. Ideal para tablas y sándwiches.",
                                originalPrice = 5.99,
                                currentPrice = 4.49,
                                stock = 20,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1486299267070-83823f5448dd?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-5",
                                name = "Fresas Orgánicas Silvestres (500g)",
                                description = "Fresas rojas y dulces recolectadas a mano. Sin pesticidas químicos, 100% orgánicas.",
                                originalPrice = 4.99,
                                currentPrice = 4.99,
                                stock = 18,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-6",
                                name = "Salmón Noruego Fresco (400g)",
                                description = "Filete de salmón de captura sostenible, rico en Omega-3. Sellado al vacío para máxima frescura.",
                                originalPrice = 18.50,
                                currentPrice = 15.99,
                                stock = 8,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-7",
                                name = "Café de Especialidad Molido (340g)",
                                description = "Café arábico de altura, notas de chocolate y frutos rojos. Origen único de cooperativa local.",
                                originalPrice = 12.00,
                                currentPrice = 12.00,
                                stock = 25,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500&auto=format&fit=crop"
                            ),
                            Product(
                                id = "prod-8",
                                name = "Yogurt Griego Natural (1kg)",
                                description = "Yogurt griego estilo tradicional sin azúcar añadido, textura extra cremosa y alto contenido proteico.",
                                originalPrice = 7.50,
                                currentPrice = 5.99,
                                stock = 15,
                                adminId = mockAdminId,
                                imageUrl = "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=500&auto=format&fit=crop"
                            )
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getProducts(): Flow<List<Product>> {
        // Asynchronously fetch products from API and save to local DB (Offline-First cache sync)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getProducts()
                if (response.isSuccessful && response.body() != null) {
                    val apiProducts = response.body()!!
                    if (apiProducts.isNotEmpty()) {
                        productDao.clearAllProducts()
                        productDao.insertProducts(apiProducts)
                    }
                }
            } catch (e: Exception) {
                // Server offline, fallback silently to local Room cache
                e.printStackTrace()
            }
        }
        // Return database flow as the Single Source of Truth
        return productDao.getProducts()
    }

    override suspend fun getProductById(id: String): Product? = productDao.getProductById(id)

    override fun getOffers(): Flow<List<Product>> = productDao.getOffers()

    override fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)
}
