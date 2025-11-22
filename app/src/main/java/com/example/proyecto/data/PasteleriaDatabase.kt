package com.example.proyecto.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyecto.model.Usuario
import com.example.proyecto.model.Pedido
import com.example.proyecto.model.Producto
import com.example.proyecto.model.DetallePedido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Usuario::class,
        Pedido::class,
        Producto::class,
        DetallePedido::class
    ], version = 1
)
abstract class PasteleriaDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun productoDao(): ProductoDao
    abstract fun detallePedidoDao(): DetallePedidoDao

    companion object {
        @Volatile
        private var database: PasteleriaDatabase? = null

        fun getDatabase(context: Context): PasteleriaDatabase {
            return database ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PasteleriaDatabase::class.java,
                    "pastel.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            insertarDatosPorDefecto(database!!)
                        }
                    }
                })
                    .build()
                database = instance
                instance
            }
        }

        private suspend fun insertarDatosPorDefecto(db: PasteleriaDatabase) {
            // Insertar usuarios
            val usuarioDao = db.usuarioDao()
            val usuarios = listOf(
                Usuario(nombre = "admin", contrasena = "1234", correo = "admin@pastel.cl"),
                Usuario(nombre = "cliente", contrasena = "1234", correo = "cliente@pastel.cl"),
            )
            usuarios.forEach { usuarioDao.insertar(it) }

            // Insertar productos
            val productoDao = db.productoDao()
            val productos = listOf(
                Producto(
                    nombreProducto = "Torta Selva Negra",
                    descripcion = "Bizcocho de chocolate con crema chantilly, cerezas y ralladura de chocolate.",
                    precio = 29990.0,
                    imagen = "selva_negra.jpg",
                    stock = 10,
                    categoria = "Tortas"
                ),

                Producto(
                    nombreProducto = "Cheesecake de Frutilla",
                    descripcion = "Base de galleta, cheesecake cremoso y cobertura de frutilla natural.",
                    precio = 25990.0,
                    imagen = "cheesecake_frutilla.jpg",
                    stock = 10,
                    categoria = "Tortas"
                ),

                Producto(
                    nombreProducto = "Brownie Clásico",
                    descripcion = "Brownie húmedo de chocolate con nueces tostadas.",
                    precio = 3990.0,
                    imagen = "brownie_clasico.jpg",
                    stock = 20,
                    categoria = "Repostería"
                ),

                Producto(
                    nombreProducto = "Cupcake Vainilla",
                    descripcion = "Cupcake suave de vainilla con buttercream decorado.",
                    precio = 2490.0,
                    imagen = "cupcake_vainilla.jpg",
                    stock = 25,
                    categoria = "Cupcakes"
                ),

                Producto(
                    nombreProducto = "Alfajor Maicena",
                    descripcion = "Clásico alfajor relleno de manjar y coco rallado.",
                    precio = 1490.0,
                    imagen = "alfajor_maicena.jpg",
                    stock = 30,
                    categoria = "Galletas"
                ),

                Producto(
                    nombreProducto = "Tarta de Limón",
                    descripcion = "Base crocante con crema de limón y merengue italiano.",
                    precio = 8990.0,
                    imagen = "tarta_limon.jpg",
                    stock = 8,
                    categoria = "Tartas"
                )
            )
            productos.forEach { productoDao.insertarProducto(it) }
        }
    }
}