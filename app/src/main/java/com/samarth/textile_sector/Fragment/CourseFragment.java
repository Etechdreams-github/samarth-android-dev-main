package com.samarth.textile_sector.Fragment;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.samarth.textile_sector.Adapter.ViewPagerAdapter;
import com.samarth.textile_sector.Common.CustomViewPager;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.google.android.material.tabs.TabLayout;

@SuppressLint("ValidFragment")
public class CourseFragment extends Fragment {
    private TrainingCenterActivity mContext;
    private ViewPager mPager;
    private TabLayout tabLayout;
    private CustomViewPager viewPager;
    View view;
    int pageno = 0;
    ViewPagerAdapter mAdapter;

    ProgressDialog progress;
    Session sessionManager;


    @SuppressLint("ValidFragment")

    public CourseFragment(int position) {
        pageno = position;
    }

    public CourseFragment newInstance() {
        CourseFragment fragment = new CourseFragment(pageno);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mContext = (TrainingCenterActivity) getActivity();
        view = inflater.inflate(R.layout.trainingcenter, container, false);
        sessionManager = new Session(getActivity());
        progress = new ProgressDialog(getActivity());
        TrainingCenterActivity.toolbar_tittle.setText(sessionManager.getTrainingCenterName());
        return view;
    }


    @SuppressLint("NewApi")
    @Override
    public void onViewCreated(View v, Bundle savedInstanceState) {

        mContext.mDrawerToggle = new ActionBarDrawerToggle(getActivity(),
                mContext.mDrawerLayout, mContext.toolbar, R.string.app_name,
                R.string.app_name) {

            /** Called when a drawer has settled in a completely open state. */
            public void onDrawerOpened(View drawerView) {

            }

            /** Called when a drawer has settled in a completely closed state. */
            public void onDrawerClosed(View view) {

            }
        };

        mContext.mDrawerLayout.setDrawerListener(mContext.mDrawerToggle);
        mContext.mDrawerToggle.syncState();


       /* try {
            Field f = mContext.toolbar.getClass().getDeclaredField("mTitleTextView");
            f.setAccessible(true);
            TextView titleTextView = (TextView) f.get(mContext.toolbar);
            titleTextView.setGravity(Gravity.LEFT);
            final Toolbar.LayoutParams layoutParams = (Toolbar.LayoutParams) titleTextView.getLayoutParams();
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
            mContext.toolbar.requestLayout();

        } catch (NoSuchFieldException e) {
        } catch (IllegalAccessException e) {
        }*/

        tabLayout = (TabLayout) v.findViewById(R.id.tabs);
        mAdapter = new ViewPagerAdapter(getChildFragmentManager());
        mPager = (ViewPager) v.findViewById(R.id.viewpager);


        mAdapter.addFragment(new TrainingCenterDetailsTab(), "Training Center");
        mAdapter.addFragment(new TrainingInfraStructureTab(), "Training Infrastructure");

        mAdapter.addFragment(new Class_room_list_fragment(), "Classroom");
        mAdapter.addFragment(new Lab_list_fragment(), "Lab");
        // mAdapter.addFragment(new SettingsFragment(), "Settings");

        mPager.setAdapter(mAdapter);
        //Notice how the Tab Layout links with the Pager Adapter
        tabLayout.setTabsFromPagerAdapter(mAdapter);
        mPager.setCurrentItem(pageno, false);
        //Notice how The Tab Layout adn View Pager object are linked
        tabLayout.setupWithViewPager(mPager);
        mPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {


            }

            @Override
            public void onPageSelected(int position) {
                try {


                } catch (Exception e) {

                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

}
