package com.danp.shop_app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.danp.shop_app.data.model.Converters
import com.danp.shop_app.data.model.Offer
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.OrderItem
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.data.model.User

@Database(
    entities = [User::class, Product::class, Offer::class, Order::class, OrderItem::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ShopDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var Instance: ShopDatabase? = null

        fun getDatabase(context: Context): ShopDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ShopDatabase::class.java,
                    "shop_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { Instance = it }
            }
        }
    }
}
