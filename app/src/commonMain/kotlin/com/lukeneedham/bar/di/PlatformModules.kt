package com.lukeneedham.bar.di

import org.koin.core.module.Module

/** The modules of what only the platform provides, which `KoinModules` adds to the shared ones. */
expect fun platformModules(): List<Module>
