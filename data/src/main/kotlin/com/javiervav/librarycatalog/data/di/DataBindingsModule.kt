package com.javiervav.librarycatalog.data.di

import com.javiervav.librarycatalog.data.datasource.local.AndroidMemberCardImagePreparer
import com.javiervav.librarycatalog.data.datasource.local.ComicNewsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.FavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.FileMemberCardImageStore
import com.javiervav.librarycatalog.data.datasource.local.MemberCardImageStore
import com.javiervav.librarycatalog.data.datasource.local.MemberCardImagePreparer
import com.javiervav.librarycatalog.data.datasource.local.MemberCardsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.RoomComicNewsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.RoomFavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.RoomMemberCardsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.ComicNewsRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.OpacCatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.OpacComicNewsRemoteDataSource
import com.javiervav.librarycatalog.data.repository.DefaultCatalogRepository
import com.javiervav.librarycatalog.data.repository.DefaultComicNewsRepository
import com.javiervav.librarycatalog.data.repository.DefaultFavoritesRepository
import com.javiervav.librarycatalog.data.repository.DefaultMemberCardRepository
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataBindingsModule {

    @Binds
    abstract fun bindCatalogRepository(impl: DefaultCatalogRepository): CatalogRepository

    @Binds
    abstract fun bindCatalogRemoteDataSource(impl: OpacCatalogRemoteDataSource): CatalogRemoteDataSource

    @Binds
    abstract fun bindFavoritesLocalDataSource(impl: RoomFavoritesLocalDataSource): FavoritesLocalDataSource

    @Binds
    abstract fun bindFavoritesRepository(impl: DefaultFavoritesRepository): FavoritesRepository

    @Binds
    abstract fun bindMemberCardsLocalDataSource(impl: RoomMemberCardsLocalDataSource): MemberCardsLocalDataSource

    @Binds
    abstract fun bindMemberCardImageStore(impl: FileMemberCardImageStore): MemberCardImageStore

    @Binds
    abstract fun bindMemberCardImagePreparer(impl: AndroidMemberCardImagePreparer): MemberCardImagePreparer

    @Binds
    abstract fun bindMemberCardRepository(impl: DefaultMemberCardRepository): MemberCardRepository

    @Binds
    abstract fun bindComicNewsRemoteDataSource(impl: OpacComicNewsRemoteDataSource): ComicNewsRemoteDataSource

    @Binds
    abstract fun bindComicNewsLocalDataSource(impl: RoomComicNewsLocalDataSource): ComicNewsLocalDataSource

    @Binds
    abstract fun bindComicNewsRepository(impl: DefaultComicNewsRepository): ComicNewsRepository
}
