package com.example.viewer.di

import android.content.Context
import androidx.room.Room
import com.example.viewer.core.data.db.PortoDatabase
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.engine.api.DocumentEngine
import com.example.viewer.engine.code.TextDocumentEngine
import com.example.viewer.engine.pdf.PdfDocumentEngine
import com.example.viewer.engine.richtext.RichTextEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): PortoDatabase =
        Room.databaseBuilder(context, PortoDatabase::class.java, "porto.db")
            .build()

    @Provides fun documents(db: PortoDatabase) = db.documents()
    @Provides fun metrics(db: PortoDatabase) = db.metrics()

    @Provides
    @IoDispatcher
    fun io(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun engines(
        text: TextDocumentEngine,
        pdf: PdfDocumentEngine,
        rich: RichTextEngine,
    ): Set<DocumentEngine> = setOf(text, pdf, rich)
}
